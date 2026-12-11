-- Midad initial schema
-- Apply through Supabase migrations after reviewing the project settings.
-- Client access is constrained by RLS. Never place a service-role key in the Android app.

create extension if not exists pgcrypto;

create table if not exists public.profiles (
    id uuid primary key references auth.users(id) on delete cascade,
    display_name text not null check (char_length(display_name) between 2 and 40),
    bio text not null default '' check (char_length(bio) <= 300),
    avatar_path text,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

create table if not exists public.works (
    id uuid primary key default gen_random_uuid(),
    author_id uuid not null references public.profiles(id) on delete cascade,
    title text not null check (char_length(title) between 1 and 120),
    description text not null default '' check (char_length(description) <= 2000),
    work_type text not null check (work_type in ('novel','short_story','poetry','quotes','thoughts','other')),
    category text,
    cover_path text,
    status text not null default 'draft' check (status in ('draft','published','completed','paused')),
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    published_at timestamptz
);

create table if not exists public.chapters (
    id uuid primary key default gen_random_uuid(),
    work_id uuid not null references public.works(id) on delete cascade,
    author_id uuid not null references public.profiles(id) on delete cascade,
    chapter_number integer not null check (chapter_number > 0),
    title text not null check (char_length(title) between 1 and 160),
    body text not null default '',
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    unique (work_id, chapter_number)
);

create table if not exists public.bookmarks (
    user_id uuid not null references public.profiles(id) on delete cascade,
    work_id uuid not null references public.works(id) on delete cascade,
    created_at timestamptz not null default now(),
    primary key (user_id, work_id)
);

create table if not exists public.reading_progress (
    user_id uuid not null references public.profiles(id) on delete cascade,
    work_id uuid not null references public.works(id) on delete cascade,
    chapter_id uuid references public.chapters(id) on delete set null,
    progress_percent numeric(5,2) not null default 0 check (progress_percent between 0 and 100),
    updated_at timestamptz not null default now(),
    primary key (user_id, work_id)
);

create table if not exists public.reviews (
    id uuid primary key default gen_random_uuid(),
    work_id uuid not null references public.works(id) on delete cascade,
    user_id uuid not null references public.profiles(id) on delete cascade,
    rating smallint not null check (rating between 1 and 5),
    body text not null default '' check (char_length(body) <= 1500),
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    unique (work_id, user_id)
);

create table if not exists public.communities (
    id uuid primary key default gen_random_uuid(),
    work_id uuid unique references public.works(id) on delete cascade,
    name text not null check (char_length(name) between 2 and 120),
    description text not null default '' check (char_length(description) <= 500),
    created_at timestamptz not null default now()
);

create table if not exists public.community_members (
    community_id uuid not null references public.communities(id) on delete cascade,
    user_id uuid not null references public.profiles(id) on delete cascade,
    joined_at timestamptz not null default now(),
    primary key (community_id, user_id)
);

create table if not exists public.community_posts (
    id uuid primary key default gen_random_uuid(),
    community_id uuid not null references public.communities(id) on delete cascade,
    author_id uuid not null references public.profiles(id) on delete cascade,
    body text not null check (char_length(body) between 1 and 4000),
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

create table if not exists public.content_reports (
    id uuid primary key default gen_random_uuid(),
    reporter_id uuid not null references public.profiles(id) on delete cascade,
    target_type text not null check (target_type in ('work','chapter','review','community_post','profile')),
    target_id uuid not null,
    reason text not null check (char_length(reason) between 5 and 1000),
    status text not null default 'open' check (status in ('open','reviewing','resolved','dismissed')),
    created_at timestamptz not null default now()
);

create table if not exists public.xp_events (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null references public.profiles(id) on delete cascade,
    event_type text not null,
    points integer not null check (points between 1 and 1000),
    source_id uuid,
    created_at timestamptz not null default now()
);

create index if not exists works_published_created_idx on public.works(status, published_at desc);
create index if not exists works_author_idx on public.works(author_id, updated_at desc);
create index if not exists chapters_work_number_idx on public.chapters(work_id, chapter_number);
create index if not exists reviews_work_idx on public.reviews(work_id, created_at desc);
create index if not exists posts_community_created_idx on public.community_posts(community_id, created_at desc);
create index if not exists xp_user_created_idx on public.xp_events(user_id, created_at desc);

-- Automatically create one discussion community for each newly created work.
create or replace function public.create_work_community()
returns trigger
language plpgsql
security definer
set search_path = public
as $$
begin
    insert into public.communities (work_id, name, description)
    values (new.id, new.title, 'مجتمع القرّاء لمناقشة هذا العمل.');
    return new;
end;
$$;

drop trigger if exists works_create_community on public.works;
create trigger works_create_community
after insert on public.works
for each row execute function public.create_work_community();

alter table public.profiles enable row level security;
alter table public.works enable row level security;
alter table public.chapters enable row level security;
alter table public.bookmarks enable row level security;
alter table public.reading_progress enable row level security;
alter table public.reviews enable row level security;
alter table public.communities enable row level security;
alter table public.community_members enable row level security;
alter table public.community_posts enable row level security;
alter table public.content_reports enable row level security;
alter table public.xp_events enable row level security;

-- Profiles: public reading profile, owner-managed fields.
create policy "Profiles are readable" on public.profiles
for select to authenticated using (true);
create policy "Users create own profile" on public.profiles
for insert to authenticated with check (id = auth.uid());
create policy "Users update own profile" on public.profiles
for update to authenticated using (id = auth.uid()) with check (id = auth.uid());

-- Works: published works are discoverable; drafts remain author-only.
create policy "Published works or own drafts are readable" on public.works
for select to authenticated
using (status <> 'draft' or author_id = auth.uid());
create policy "Users create own works" on public.works
for insert to authenticated with check (author_id = auth.uid());
create policy "Authors update own works" on public.works
for update to authenticated using (author_id = auth.uid()) with check (author_id = auth.uid());
create policy "Authors delete own works" on public.works
for delete to authenticated using (author_id = auth.uid());

-- Chapters inherit visibility from their parent work.
create policy "Readable work chapters" on public.chapters
for select to authenticated
using (
    exists (
        select 1 from public.works w
        where w.id = chapters.work_id and (w.status <> 'draft' or w.author_id = auth.uid())
    )
);
create policy "Authors manage chapters" on public.chapters
for all to authenticated
using (author_id = auth.uid())
with check (
    author_id = auth.uid()
    and exists (select 1 from public.works w where w.id = work_id and w.author_id = auth.uid())
);

-- Personal reading data.
create policy "Users manage own bookmarks" on public.bookmarks
for all to authenticated using (user_id = auth.uid()) with check (user_id = auth.uid());
create policy "Users manage own progress" on public.reading_progress
for all to authenticated using (user_id = auth.uid()) with check (user_id = auth.uid());

-- Reviews are visible for published works; each reader controls their own review.
create policy "Reviews of visible works are readable" on public.reviews
for select to authenticated
using (exists (select 1 from public.works w where w.id = reviews.work_id and w.status <> 'draft'));
create policy "Users manage own reviews" on public.reviews
for all to authenticated
using (user_id = auth.uid())
with check (
    user_id = auth.uid()
    and exists (select 1 from public.works w where w.id = work_id and w.status <> 'draft')
);

-- Communities and membership.
create policy "Communities are discoverable" on public.communities
for select to authenticated using (true);
create policy "Users join as themselves" on public.community_members
for insert to authenticated with check (user_id = auth.uid());
create policy "Members list own memberships" on public.community_members
for select to authenticated using (user_id = auth.uid());
create policy "Users leave own communities" on public.community_members
for delete to authenticated using (user_id = auth.uid());

create policy "Members read community posts" on public.community_posts
for select to authenticated
using (exists (
    select 1 from public.community_members m
    where m.community_id = community_posts.community_id and m.user_id = auth.uid()
));
create policy "Members create posts as themselves" on public.community_posts
for insert to authenticated
with check (
    author_id = auth.uid()
    and exists (
        select 1 from public.community_members m
        where m.community_id = community_id and m.user_id = auth.uid()
    )
);
create policy "Authors update own posts" on public.community_posts
for update to authenticated using (author_id = auth.uid()) with check (author_id = auth.uid());
create policy "Authors delete own posts" on public.community_posts
for delete to authenticated using (author_id = auth.uid());

-- Reports can be submitted by signed-in users; only trusted moderators/service role should review them.
create policy "Users submit reports as themselves" on public.content_reports
for insert to authenticated with check (reporter_id = auth.uid());
create policy "Users view own reports" on public.content_reports
for select to authenticated using (reporter_id = auth.uid());

-- XP is server-authoritative: clients may read their own events but cannot award points.
create policy "Users read own XP events" on public.xp_events
for select to authenticated using (user_id = auth.uid());

grant select, insert, update on public.profiles to authenticated;
grant select, insert, update, delete on public.works to authenticated;
grant select, insert, update, delete on public.chapters to authenticated;
grant select, insert, update, delete on public.bookmarks to authenticated;
grant select, insert, update, delete on public.reading_progress to authenticated;
grant select, insert, update, delete on public.reviews to authenticated;
grant select on public.communities to authenticated;
grant select, insert, delete on public.community_members to authenticated;
grant select, insert, update, delete on public.community_posts to authenticated;
grant select, insert on public.content_reports to authenticated;
grant select on public.xp_events to authenticated;
