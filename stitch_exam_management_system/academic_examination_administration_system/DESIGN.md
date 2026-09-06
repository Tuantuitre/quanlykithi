---
name: Academic Examination Administration System
colors:
  surface: '#f8f9ff'
  surface-dim: '#cbdbf5'
  surface-bright: '#f8f9ff'
  surface-container-lowest: '#ffffff'
  surface-container-low: '#eff4ff'
  surface-container: '#e5eeff'
  surface-container-high: '#dce9ff'
  surface-container-highest: '#d3e4fe'
  on-surface: '#0b1c30'
  on-surface-variant: '#444651'
  inverse-surface: '#213145'
  inverse-on-surface: '#eaf1ff'
  outline: '#757682'
  outline-variant: '#c5c5d3'
  surface-tint: '#4059aa'
  primary: '#00236f'
  on-primary: '#ffffff'
  primary-container: '#1e3a8a'
  on-primary-container: '#90a8ff'
  inverse-primary: '#b6c4ff'
  secondary: '#006a61'
  on-secondary: '#ffffff'
  secondary-container: '#86f2e4'
  on-secondary-container: '#006f66'
  tertiary: '#00246b'
  on-tertiary: '#ffffff'
  tertiary-container: '#00389a'
  on-tertiary-container: '#8da9ff'
  error: '#ba1a1a'
  on-error: '#ffffff'
  error-container: '#ffdad6'
  on-error-container: '#93000a'
  primary-fixed: '#dce1ff'
  primary-fixed-dim: '#b6c4ff'
  on-primary-fixed: '#00164e'
  on-primary-fixed-variant: '#264191'
  secondary-fixed: '#89f5e7'
  secondary-fixed-dim: '#6bd8cb'
  on-secondary-fixed: '#00201d'
  on-secondary-fixed-variant: '#005049'
  tertiary-fixed: '#dbe1ff'
  tertiary-fixed-dim: '#b4c5ff'
  on-tertiary-fixed: '#00174b'
  on-tertiary-fixed-variant: '#003ea8'
  background: '#f8f9ff'
  on-background: '#0b1c30'
  surface-variant: '#d3e4fe'
typography:
  display-lg:
    fontFamily: Be Vietnam Pro
    fontSize: 32px
    fontWeight: '700'
    lineHeight: 40px
    letterSpacing: -0.02em
  headline-lg:
    fontFamily: Be Vietnam Pro
    fontSize: 24px
    fontWeight: '600'
    lineHeight: 32px
    letterSpacing: -0.015em
  headline-md:
    fontFamily: Be Vietnam Pro
    fontSize: 20px
    fontWeight: '600'
    lineHeight: 28px
    letterSpacing: -0.01em
  headline-sm:
    fontFamily: Be Vietnam Pro
    fontSize: 16px
    fontWeight: '600'
    lineHeight: 24px
  body-lg:
    fontFamily: Be Vietnam Pro
    fontSize: 16px
    fontWeight: '400'
    lineHeight: 24px
  body-md:
    fontFamily: Be Vietnam Pro
    fontSize: 14px
    fontWeight: '400'
    lineHeight: 20px
  body-sm:
    fontFamily: Be Vietnam Pro
    fontSize: 12px
    fontWeight: '400'
    lineHeight: 16px
  label-md:
    fontFamily: Be Vietnam Pro
    fontSize: 13px
    fontWeight: '500'
    lineHeight: 18px
  label-sm:
    fontFamily: Be Vietnam Pro
    fontSize: 11px
    fontWeight: '600'
    lineHeight: 14px
    letterSpacing: 0.04em
  data-tabular:
    fontFamily: Be Vietnam Pro
    fontSize: 13px
    fontWeight: '500'
    lineHeight: 18px
rounded:
  sm: 0.125rem
  DEFAULT: 0.25rem
  md: 0.375rem
  lg: 0.5rem
  xl: 0.75rem
  full: 9999px
spacing:
  space-2xs: 0.25rem
  space-xs: 0.5rem
  space-sm: 0.75rem
  space-md: 1rem
  space-lg: 1.5rem
  space-xl: 2rem
  space-2xl: 2.5rem
  space-3xl: 3.5rem
  sidebar-width: 16.5rem
  sidebar-collapsed-width: 4.5rem
  table-cell-padding-y: 0.625rem
  table-cell-padding-x: 0.875rem
---

## Brand & Style
The design system delivers an Enterprise EdTech & University Portal aesthetic tailored for high-stakes academic administration, scheduling, and examination logistics. The tone is authoritative, highly disciplined, transparent, and effortlessly efficient. It communicates procedural rigor and institutional trust while delivering modern web ergonomics to university registrars, department heads, and exam proctors.

### Design Movement: Modern Academic Minimalist & Structured Data Architecture
The design language avoids superficial decoration, leaning instead into precise structural grids, crisp low-contrast borders, refined information density, and focused functional color cues. By marrying high-density desktop productivity patterns with contemporary typographic clarity, the interface makes complex workflows—such as multi-tier schedule conflict resolution and Excel-driven bulk candidate allocation—stress-free and immune to operational error.

### Emotional Goals
- **Absolute Reliability:** Every data table, conflict banner, and validation pill instills confidence in accuracy and transactional integrity.
- **Clarity Under Pressure:** High visual distinction for validation failures (crimson error states), actionable drafts (amber badges), and verified states (emerald markers) prevents human oversight during exam sessions.
- **Academic Prestige:** Deep navy tones grounded in clean slate surfaces project the intellectual seriousness and organizational standard of leading academic institutions.

## Colors
The palette balances institutional authority with cutting-edge analytical clarity. It enforces semantic discipline across all administrative interfaces.

### Role Hierarchy & Application Rules
- **Primary (`#1e3a8a` - Deep Indigo):** Represents administrative governance, institutional identity, primary action triggers, and active navigation nodes. Applied to high-priority buttons, active sidebar selections, and main table headers.
- **Secondary (`#0d9488` - Deep Teal) & Accent (`#06b6d4` - Cyan):** Signals procedural progression, algorithmic tasks (such as auto-generating candidate room assignments), active stepper progress, and secondary interactive accents.
- **Tertiary (`#2563eb` - Royal Blue):** Used for interactive links, focused state indicators, selection checkmarks, and secondary callouts.
- **Neutral Foundation:**
  - `Surface Root`: `#f8fafc` (Slate 50) for canvas backgrounds.
  - `Surface Card & Table`: `#ffffff` (Pure White) with `#e2e8f0` (Slate 200) structural boundaries.
  - `Text Hierarchy`: Primary `#0f172a` (Slate 900) for headers and data values; Muted `#64748b` (Slate 500) for table column descriptions and metadata labels.
- **Semantic Intent:**
  - **Danger / Conflict (`#e11d48`):** Highlighting Excel parsing schema mismatches, duplicate candidate IDs, room capacity overages, and schedule collision warnings.
  - **Success / Verified (`#059669`):** Completed room allocations, error-free file processing, and published session states.
  - **Warning / Review (`#d97706`):** Draft schedules, unassigned proctor rosters, and pending supervisor sign-offs.

## Typography
Typography is engineered for maximum legibility in Vietnamese diacritics and dense tabular outputs using **Be Vietnam Pro**. 

### Tabular Figures & Numerical Precision
All administrative data grids, candidate index numbers (SBD), room capacities, timestamps, and exam shifts must enforce CSS `font-variant-numeric: tabular-nums` via the `data-tabular` token. This guarantees clean vertical alignment across thousands of rows during real-time filtering.

### Scale Strategy
- **Titles & Major KPI Summaries:** Use `headline-lg` and `display-lg` with tightened letter spacing (`-0.02em`) to ground analytical dashboards.
- **Navigation & Form Context:** Controlled by `label-md` and `body-md` to preserve vertical screen real estate for massive data tables.
- **Status Tags & Column Headers:** Rendered with `label-sm` in full uppercase with expanded tracking (`0.04em`) to establish visual hierarchy without relying heavily on color fills alone.

## Layout & Spacing
The layout leverages a structural fixed-rail sidebar combined with a high-density fluid content stage, maximizing horizontal canvas width for tabular data and split-screen validation views.

### Screen Layout Matrix
- **Admin Fixed Rail (Left):** Width `16.5rem` (`sidebar-width`), collapsing to `4.5rem` on sub-desktop viewpoints (`< 1280px`).
- **Main Canvas:** Dynamic fluid container stretching to `100% - sidebar-width` with a minimum width safeguard of `1024px` for data manipulation screens.
- **Canvas Edge Margins:**
  - Desktop (`>= 1440px`): `space-xl` (32px) padding surrounding the operational dashboard.
  - Workstation / Laptop (`1024px - 1439px`): `space-lg` (24px) padding.
  - Tablet Fallback (`< 1024px`): `space-md` (16px) padding with forced horizontal scrolling on data tables.

### Density and Data Rhythm
Vertical cadence adheres to an 8px grid (sub-divided to 4px for table cells and form controls). Data tables adopt a compact vertical padding of `table-cell-padding-y: 0.625rem` (10px) to maximize row visibility above the fold without causing visual crowding.

## Elevation & Depth
Visual hierarchy relies on clean surface layering, structural line boundaries, and subtle, low-blur atmospheric drop shadows. The design system rejects intense skeuomorphism and excessive blur radii to maintain crisp data readability.

### Elevation Hierarchy
1. **Canvas Level (Ground):** Background tone `#f8fafc`. Completely non-elevated.
2. **Structural Panels (Level 0):** Data tables, KPI metric containers, and filter toolbars rest on pure white `#ffffff` bounded by a 1px solid border (`#e2e8f0`).
3. **Floating Contextual Containers (Level 1):** Dropdowns, action popovers, and sticky header summaries use `0 4px 12px -2px rgba(15, 23, 42, 0.08)`.
4. **Modals & Drawer Overlays (Level 2):** Excel import mapping panels, conflict diagnostic drawers, and critical confirmation dialogs use `0 20px 25px -5px rgba(15, 23, 42, 0.12), 0 8px 10px -6px rgba(15, 23, 42, 0.06)` combined with a 40% Slate-900 frosted backdrop blur (`backdrop-filter: blur(4px)`).

## Shapes
The shape ecosystem uses a disciplined **Soft (1)** curve baseline. Controlled corner radii convey technical precision and academic institutional stability.

- **Standard Elements (Buttons, Inputs, Table Cells):** `0.25rem` (4px). Clean, architectonic, and space-efficient.
- **Cards, Panels & Modal Shells:** `0.5rem` (8px). Softens large modules without wasting layout real estate.
- **Pills, Stepper Nodes & Status Badges:** Fully rounded (`9999px`) to create clear shape differentiation between interactive structural panels and atomic status labels.

## Components

### 1. Navigation Sidebar
- **Structure:** Dark academic tone (`#0f172a` or deep indigo-slate `#1e293b`) with high-contrast text.
- **Active State:** Solid primary accent left border (3px `#2563eb`), background fill in `#1e3a8a` at 30% opacity, crisp white label text.
- **Submenus:** Nested indentation (`space-lg`) with muted icon indicators (`#94a3b8`).

### 2. Stepper Flow (Candidate / Schedule Excel Import)
- **Visual Design:** A horizontal 5-step interactive workflow: `Upload` -> `Validate Schema` -> `Preview & Conflict Resolution` -> `Room Assignment` -> `Finalize`.
- **States:**
  - *Completed:* Emerald circle (`#059669`) with white check icon and solid connecting track.
  - *Current Active:* Deep Navy border with cyan inner core (`#06b6d4`), bold title text.
  - *Upcoming:* Muted slate outline (`#cbd5e1`), subtle text.
  - *Has Error:* Crimson badge pulse (`#e11d48`) indicating step rows requiring user intervention.

### 3. Data Tables & Validation Highlight
- **Header:** Slate 100 (`#f1f5f9`) background, sticky top, text in `label-sm` Slate 600 uppercase.
- **Tabular Figures:** Candidate IDs (SBD), room capacities, and time slots use `data-tabular`.
- **Validation Error Highlighting:** Rows with schema errors or scheduling clashes feature an absolute left accent indicator (3px crimson `#e11d48`) and a soft crimson background tint (`#fff1f2`). Hovering reveals a contextual diagnostic tooltip explaining the specific Excel cell error (e.g., "Mã môn học không tồn tại", "Trùng ca thi với SBD 2024-0012").

### 4. Status Badges & Pills
- **Draft / In Progress:** Amber pill (`bg-amber-50`, `text-amber-800`, border `1px solid #fde68a`).
- **Validated / Scheduled:** Emerald pill (`bg-emerald-50`, `text-emerald-800`, border `1px solid #a7f3d0`).
- **Conflict / Rejected:** Crimson pill (`bg-rose-50`, `text-rose-800`, border `1px solid #fecdd3`).
- **Processing / Running:** Cyan-Teal pill (`bg-teal-50`, `text-teal-800`, with a pulsing dot indicator).

### 5. Buttons & Form Fields
- **Primary Button:** `#1e3a8a` fill, white text, 4px corner radius, hover state `#1e40af`.
- **Secondary / Action Button:** `#0d9488` fill for batch actions (e.g., "Phân phòng tự động").
- **Inputs:** Slate 50 background on idle, switching to white on focus with a crisp `2px` focus ring in `#2563eb` and zero layout shift.

### 6. KPI Metric Cards
- **Architecture:** Crisp `#ffffff` container, subtle `#e2e8f0` border, `0.5rem` radius.
- **Content Flow:** Icon with soft contextual wash (top right), uppercase metric title (`label-sm`), bold display value in tabular numerals (`display-lg`), and bottom progress/delta micro-copy.