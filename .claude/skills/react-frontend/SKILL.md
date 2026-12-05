---
name: react-frontend
description: Conventions for React + Vite + Redux Toolkit + React Hook Form + Tailwind CSS (custom-built components, no prebuilt UI library) + React Router + Jest/RTL projects. Use when writing/modifying React frontend code.
---

# React Frontend Skill

Stack: **Vite + React + Redux Toolkit + React Hook Form + Tailwind CSS (plain) + React Router + Jest + React Testing Library**.

Apply together with the `clean-code-architecture` skill (naming, SOLID, short functions...) — this skill only adds React-specific conventions.

## MANDATORY OUTPUT SIZE RULES (most important, always follow)

- **At most 20 non-test files created/modified per task** in one coding pass (test files do not count toward the limit). If a task needs more than 20 non-test files, stop, tell the user it will be split into several batches, and propose a split (e.g. batch 1 pure UI components, batch 2 hooks/logic, batch 3 Redux wiring).
- **At most 500 lines per file.** If a file absolutely must exceed 500 lines (rare when split properly), you MUST print a clear warning in the result report, for example:
  ```
  ⚠️ WARNING: ComponentX.tsx has 612 lines, exceeding the recommended 500-line limit.
  Reason: [explain why it could not be split / or propose how to split it]
  ```
- Preferred solution: **split components** instead of writing one big file. See "Component splitting principles" below — most cases of exceeding 500 lines signal a component doing too much; split it before considering "accepting" the overrun.

## Folder structure (feature-based)

```
src/
├── app/                    # Redux store config, root reducer
│   └── store.ts
├── features/                # one folder per feature
│   └── order/
│       ├── components/      # components used only in this feature
│       ├── hooks/           # feature-specific custom hooks
│       ├── orderSlice.ts    # Redux slice
│       ├── orderApi.ts      # API calls (RTK Query or plain fetch)
│       └── types.ts
├── components/              # app-wide shared components (Button, Input, Modal...)
│   └── Button/
│       ├── Button.tsx
│       └── Button.test.tsx
├── hooks/                   # shared hooks (useDebounce, useLocalStorage...)
├── routes/                  # route definitions, React Router
├── lib/                     # pure helpers (date formatting, validation...)
└── styles/                  # Tailwind config, global css
```

## Component splitting principles (main reason files stay < 500 lines)

1. **1 component = 1 display responsibility.** If a component both renders UI and contains a lot of complex computation → extract the logic into a custom hook (`useOrderForm`, `useOrderList`...).
2. **Split by UI composition**, do not write one big component that holds everything:
   - Separate "container" components (wired to Redux/data) from "presentational" components (only receive props, render pure UI) once the component is complex enough.
   - Long form → split each field group into a child component (`OrderFormBasicInfo`, `OrderFormItems`...) instead of one `OrderForm.tsx` containing every input.
3. **List/Table** → separate `XxxListItem.tsx` from `XxxList.tsx` (the list only handles looping + empty/loading state; the item renders one row).
4. **Do not create a component just for the sake of splitting** if it is not reused and does not improve readability — splitting needs a clear reason (reuse, easier isolated testing, or reduced complexity), not done mechanically.

## Redux Toolkit

- Each feature has its own slice (`createSlice`); do not put all state into one shared slice.
- API calls: use **RTK Query** (`createApi`) if the feature is mainly CRUD over an API — it manages cache/loading/error automatically and reduces hand-written code compared with manual `createAsyncThunk`. Use `createAsyncThunk` only when the logic is more complex than RTK Query supports.
- Selectors: write dedicated selectors (`selectOrderById`); do not read `state.order.xxx` directly scattered across components — makes it easy to change the state shape later without editing many places.
- Do not mix raw server state (unprocessed API data) and derived state (computed from other state) in the same slice field.

## React Hook Form

- Use `zodResolver` or equivalent schema validation to keep validation rules out of the component and reusable across similar forms.
- Complex fields (date picker, multi-select) → wrap in a dedicated component receiving `control` via `Controller`; do not repeat `Controller` logic in many places.
- Form object field names should match the field names of the DTO sent to the BE (reduces manual mapping code).

## Tailwind CSS (custom-built components, no UI library)

- Since no prebuilt UI library is used, **a shared set of "base components" is mandatory** (`components/Button`, `Input`, `Modal`, `Card`...) from the start — avoid every place writing its own Tailwind `className`, causing an inconsistent UI.
- Use `clsx` (or `tailwind-merge`) to combine conditional classNames; avoid error-prone manual className string concatenation.
- Do not repeat the same long className cluster in many places — if repeated > 2 times, extract a component or use `@apply` in CSS for that pattern.
- Name by design tokens where possible (colors, spacing) instead of arbitrary values repeated everywhere — configure in `tailwind.config.js` (`theme.extend`).

## React Router

- Define routes centrally in one place (`routes/index.tsx`); do not scatter `<Route>` across many files.
- Lazy load large pages with `React.lazy` + `Suspense` — avoid one big bundle hurting initial page load performance.

## Testing (Jest + React Testing Library)

- Test user-visible behavior (render, click, input, check displayed results) — do not test implementation details (internal state, private function names).
- Each shared component (`components/`) should have at least 1 test file next to it (`Button.test.tsx`).
- Complex custom hooks (`useOrderForm`...) should have their own tests using `renderHook`.
- 100% coverage is not required — prioritize testing logic (validation, computation, display conditions); no need to test simple static rendering.

## React-specific performance

- Use `useMemo`/`useCallback` only with a clear reason (avoid re-rendering a heavy child component, or avoid recomputing an expensive value) — do not use them everywhere by default since they have their own cost.
- For long lists (> ~100 items) consider virtualization (`react-window`) if there is real lag; do not apply it prematurely.
- Avoid creating new objects/arrays/functions in JSX on every render if they are passed as props to a child wrapped in `React.memo` — this breaks memoization.
