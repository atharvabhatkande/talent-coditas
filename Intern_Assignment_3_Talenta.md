# Project Assignment: Talenta — A Hiring and Recruitment Platform

## Overview

Talenta is a platform where companies post jobs, can
didates apply to them, and recruiters make hiring decisions — without recruiters having to manually read through every single application first. When a candidate applies, an intelligent panel reads their application and everything they've submitted, and hands the recruiter a clear, structured shortlist recommendation instead of a raw pile of applications.

The platform has three kinds of people, each with a different view of the product and a different set of things they're allowed to do. The whole experience should feel alive — people should see things update in front of them the moment something happens, and they should get timely emails when something needs their attention.

Build the complete product described below. Nothing here is optional unless explicitly marked as optional.

---

## Who Uses Talenta

There are exactly three roles. Every person using the platform belongs to one of these roles, and what they can see and do is strictly limited by their role.

**1. Candidate**
A Candidate looks for jobs. They can browse open job postings, build a profile with their experience, upload a resume and any supporting files (portfolio, certificates, cover letter), and apply to jobs. A Candidate can only see and manage their own applications — they cannot see who else applied to a job, or how their application compares to anyone else's.

**2. Recruiter**
A Recruiter hires for open roles. They can create job postings, see every application submitted for their postings, review the intelligent panel's findings on each candidate, move candidates through stages, schedule interviews, and make final hiring decisions. A Recruiter can only see applications for postings they created or are assigned to — not every posting on the platform.

**3. Admin**
An Admin manages the platform itself. They can create and remove accounts, assign roles, manage the list of job categories and departments, and view all activity across every posting and every application on the platform. An Admin does not post jobs or review candidates as part of their day-to-day role, but has full visibility into the platform.

A person attempting an action outside their role should be clearly and immediately blocked. For example, a Candidate should never be able to see another Candidate's application, and a Recruiter should never be able to access another Recruiter's postings unless explicitly given access.

---

## Module 1: Accounts and Access

Nobody sets a password on Talenta. To log in, a person enters their email address, and a one-time code is sent to that email. They enter the code and are logged in. There is no separate password to remember or reset.

Once logged in, every person has a profile. Candidates build out a fuller profile: their work experience, education, skills, a profile photo, and their resume along with any other supporting files they'd like to attach. All uploaded files must be stored securely and reliably, and must load quickly whenever they're displayed or downloaded.

An Admin is the only one who can create new accounts directly and decide what role each account has. When an Admin creates an account, the person receives an email inviting them to log in for the first time.

---

## Module 2: Job Postings and Applications

This module covers both sides of applying for a job. A Recruiter can create a job posting with a title, description, requirements, and department, and publish it so Candidates can see it. A Candidate can browse all open postings, open any one of them to read the full description, and apply directly from the platform — attaching their resume, a cover letter, and any other file they think is relevant.

Once submitted, an application should be clearly tracked by both sides: the Candidate should always be able to see the current status of every application they've submitted (applied, under AI review, under recruiter review, interview stage, offer, rejected), and the Recruiter should see every application coming in for their posting, organized clearly rather than as a flat unsorted list.

---

## Module 3: The Intelligent Screening Panel

This is the heart of what makes Talenta different, and it is the part of this assignment you should give the most thought and care to.

When a Candidate submits an application, it does not go straight into the Recruiter's inbox. Instead, it is first read and evaluated by a panel of independent reviewers — each one focused on a different concern, each one doing its job without a human telling it what to look for each time. Design and build **at least four such reviewers**, each with a clearly distinct responsibility. For example (you are free to design your own, as long as each has a genuinely distinct focus and adds real value):

- A reviewer that reads the resume and compares the candidate's skills and experience against the job's stated requirements, producing a clear picture of fit and any obvious gaps.
- A reviewer that reads the candidate's overall experience for relevance and progression — for instance, whether their career history reasonably builds toward this kind of role.
- A reviewer that reads the cover letter (where provided) for genuine engagement with the specific role and company, distinguishing a thoughtful, tailored application from a generic one.
- A reviewer that checks the application for completeness and internal consistency — for example, whether dates and claims across the resume and cover letter line up, and whether anything required for the posting is missing.

Each of these reviewers should genuinely read the application materials and produce its own independent findings — not just repeat a generic response. Once all reviewers have finished, their individual findings should be brought together by a final step that produces one clear, consolidated recommendation for the Recruiter: a short summary of the candidate's strengths and concerns, and an overall suggestion of whether they look like a strong fit, a possible fit, or not a fit for this role.

This entire process should run automatically the moment an application is submitted, without any person needing to trigger it manually. The Candidate and Recruiter should be able to see, in real time, that an application is currently being read by the panel, and see the panel's full findings (visible to the Recruiter only) the moment they're ready — appearing on screen without needing to refresh the page.

The quality, independence, and usefulness of this panel — not just that it technically runs — is the single most important part of this assignment.

---

## Module 4: Interview Coordination and Decisions

Once the intelligent panel has finished evaluating an application, it appears in the Recruiter's review queue along with the panel's full findings displayed clearly alongside the candidate's actual resume and cover letter. The Recruiter reads both and then moves the candidate forward in one of the following ways:

- **Move to interview** — the candidate advances, and an interview stage is opened for them, where the Recruiter can log notes and feedback as the process continues.
- **Reject** — the application is turned down, with a reason optionally shared with the Candidate.
- **Hold** — the application is kept pending for later review without immediately moving forward or rejecting.

Any decision made by the Recruiter should be reflected instantly on the Candidate's side — the Candidate should see the status of their application change live, without refreshing their page.

---

## Module 5: Candidate Portal and Offers

Every Candidate has a personal dashboard where they can see every job they've applied to and the live status of each one, updating in real time as the Recruiter moves them through stages. When a Recruiter extends an offer, it should appear immediately in the Candidate's portal along with the offer details, and the Candidate should be able to respond by accepting or declining directly from the platform. Whatever the Candidate decides should be reflected instantly on the Recruiter's side as well.

---

## Module 6: Notifications and Activity

People should never have to go looking for updates — Talenta should tell them. Build a notification system covering at least the following moments, each triggering both an email and an instantly visible update inside the platform itself:

- A one-time login code, sent the moment someone tries to log in.
- A welcome email, sent the moment an Admin creates a new account for someone.
- A confirmation to the Candidate the moment their application finishes being read by the intelligent panel and is now with the Recruiter.
- A notification to the Recruiter the moment a new application is ready in their review queue.
- A notification to the Candidate the moment their application status changes — moved to interview, put on hold, or rejected.
- A notification to the Candidate the moment an offer is extended, and a notification to the Recruiter the moment the Candidate responds to it.

Inside the platform, every person should have an activity area (for example, a notification bell or panel) that fills up with these updates the moment they happen, without needing to refresh the page. Read and unread updates should be clearly distinguishable.

---

## What "Done" Looks Like

By the end of this assignment, someone should be able to:

1. Log in without ever typing a password.
2. Browse a job posting as a Candidate, apply, and attach a resume and supporting files to the application.
3. Watch, in real time, as an intelligent panel of at least four independent reviewers reads the application and produces a genuinely useful, consolidated recommendation.
4. See a Recruiter act on that recommendation, moving the candidate forward or not, with the change reflected instantly on the Candidate's side.
5. See a Candidate receive and respond to an offer, with the outcome reflected instantly on the Recruiter's side.
6. Receive timely emails and in-platform updates at every meaningful moment along the way.
7. See every one of the above behave correctly and safely depending on whether the person doing it is a Candidate, a Recruiter, or an Admin.

This document describes the product only. How you build it — the tools, the structure, the design of each part — is entirely up to you.
