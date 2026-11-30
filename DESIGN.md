# SplitUp — Design System (`DESIGN.md`)

> **Platform:** Android (Jetpack Compose · Material 3)  
> **Mode:** Operate (fast, scannable, task-first bill splitting)  
> **Accessibility:** WCAG 2.1 AA minimum (≥ 4.5:1 normal text, ≥ 3.0:1 large text & UI controls) across Dark and Light themes.

---

## 1. Visual Principles & Hard Rules

1. **Zero unnecessary gradients:** Cards, buttons, chips, and typography use solid, flat colors. No glows, no card gradients, no gradient text.  
   - *Sole functional exception:* The subtle edge-protection fade scrim behind the floating pill navbar (and the subtle 12dp top bar fade) so floating chrome never merges visually with scrolling cards.
2. **Zero emojis:** Never use emojis anywhere in the UI. Use crisp, uniform Material Symbols (Rounded / Outlined 24dp, 2dp stroke).
3. **Functional UX copy only:** No marketing taglines, no onboarding fluff, no self-promotion. Only direct action labels and concise utility hints (e.g., *"Toque no + para criar uma comanda"*, *"Buscar comanda, amigo, item ou valor"*).
4. **Clear surface separation:** Background canvas, cards, and the floating pill navbar must occupy distinct luminance steps so elements never blur together.
5. **Single elevation language:** Use tonal surface steps + subtle `1px` structural borders rather than heavy diffused drop shadows (except a tight, clean elevation shadow on the floating pill navbar and FAB).

---

## 2. Color System (WCAG AA Verified)

Brand identity stays rooted in SplitUp's indigo-purple (`#5B4CCE`).

### Dark Theme (Default)

| Token | Hex | Usage | Verified Contrast |
|---|---|---|---|
| `background` | `#151826` | Root screen canvas | Base |
| `surfaceCard` | `#23273A` | Standard cards (checks, friends, history) | Distinct from `#151826` & navbar |
| `surfaceCardElevated` | `#2B3048` | Expanded cards / nested rows / inputs | Distinct step above card |
| `surfaceSelfCard` | `#262347` | Highlighted "Você" profile card (`1px` `#5B4CCE` border) | Distinct profile accent |
| `floatingNavSurface` | `#2E324D` | Floating pill navbar (`1px` `#43496B` border) | Distinct from `#23273A` cards |
| `bottomScrim` | `#0C0E17` → `transparent` | Bottom scrim gradient behind floating navbar | Anchors navbar |
| `primary` | `#5B4CCE` | TopBar, primary buttons, active nav pill, active chips | `6.16:1` with `#FCFEFF` |
| `primaryTextOnDark` | `#ABA1FF` | Purple text/icons directly on dark surfaces (fixes old `#5B4CCE` 2.14:1 fail) | `6.52:1` on `#23273A` |
| `onSurface` | `#FCFEFF` | Primary text & monetary totals | `16.38:1` on bg / `13.8:1` on card |
| `onSurfaceVariant` | `#C5CCE8` | Secondary labels, dates, unselected nav icons | `7.85:1` on navbar |
| `outline` | `#3B4160` | Dividers, outlined button & input borders | Crisp structural edge |
| `error` | `#F28B98` | Destructive text & icons ("Apagar", "Excluir") | `6.27:1` on `#23273A` |

### Light Theme (New)

| Token | Hex | Usage | Verified Contrast |
|---|---|---|---|
| `background` | `#F4F5FA` | Cool lavender-tinted off-white canvas | Base |
| `surfaceCard` | `#FFFFFF` | Standard cards (`1px` `#E2E5F2` border) | Clean separation on `#F4F5FA` |
| `surfaceCardElevated` | `#F0F1F8` | Nested breakdown rows / inputs | Subtle step inside `#FFFFFF` |
| `surfaceSelfCard` | `#EFEEFC` | Highlighted "Você" profile card (`1px` `#5B4CCE` border) | Distinct profile accent |
| `floatingNavSurface` | `#FFFFFF` | Floating pill navbar (`1px` `#D6DAEC` border + soft shadow) | Crisp over white scrim |
| `bottomScrim` | `#F4F5FA` → `transparent` | Bottom scrim gradient behind floating navbar | Anchors navbar |
| `primary` | `#5B4CCE` | TopBar, primary buttons, active nav pill, active chips | `6.23:1` on `#FFFFFF` / `6.23:1` white text |
| `onSurface` | `#181B2C` | Primary text & monetary totals | `17.05:1` on `#FFFFFF` |
| `onSurfaceVariant` | `#4D5370` | Secondary labels, dates, unselected nav icons | `7.54:1` on `#FFFFFF` |
| `outline` | `#D4D8E8` | Dividers, outlined button & input borders | Crisp structural edge |
| `error` | `#C62840` | Destructive text & icons ("Apagar", "Excluir") | `5.56:1` on `#FFFFFF` |

---

## 3. Typography, Spacing & Effective Screen Geometry

- **Font Family:** Clean geometric/humanist sans-serif (`Inter` / `Roboto Flex`), tabular numerals (`font-variant-numeric: tabular-nums`) on all `R$` values.
- **Scale:**
  - TopBar title: `20sp` Bold (`SplitUp`), `16sp` Bold (detail titles)
  - Section title: `20sp` SemiBold
  - Card title: `16sp` SemiBold
  - Monetary total (emphasis): `24sp–28sp` Bold
  - Body / Metadata: `14sp` Regular / `12sp` Medium
- **Radii:** Cards `14dp`, Inputs `12dp`, Chips & Buttons & Floating Navbar `9999dp` (full pill).

### 3.1 Padronização Estrita de Padding Efetivo (Zero "Pulo" entre Telas)
> **Regra de ouro:** O espaçamento percebido pelo usuário é sempre a **soma de todos os paddings e margens aninhados** (`Scaffold innerPadding` + `Column`/`LazyColumn contentPadding` + `Spacer` + margens internas de seções). Nunca acumular padding duplo. Todas as telas principais (`Comandas`, `Amigos`, `Histórico`) e secundárias (`Detalhes`) devem alinhar exatamente no mesmo grid efetivo para que trocar de aba seja 100% fluido:

- **Margem horizontal efetiva (esquerda/direita):** exatamente `16dp` em todas as telas (aplicada em um único lugar — no `contentPadding` da `LazyColumn` ou container raiz, nunca duplicada dentro de itens).
- **Distância superior efetiva (abaixo da TopAppBar sólida):** exatamente `16dp` até o topo do cabeçalho/primeiro elemento em todas as telas (sem misturar `4dp` em uma tela e `16dp` em outra).
- **Espaçamento padrão entre título da seção e conteúdo:** `12dp`.
- **Espaçamento padrão entre cards na lista:** `10dp`.
- **Padding interno padrão de cards:** `16dp`.

### 3.2 Regra de Respiro Inferior (Scroll Clearance — Nenhum Conteúdo Oculto)
> **Regra básica:** Nenhum card, item, total ou botão pode ficar escondido atrás da barra de navegação flutuante ou do botão `+` (FAB) ao rolar até o final da tela. Toda lista/tela rolável deve aplicar `contentPadding(bottom = ...)` suficiente para que o último elemento suba completamente acima de toda a chrome flutuante:

- **Telas COM FAB + Navbar Flutuante (`Comandas`, `Amigos`):** `bottom = 176dp` (`16dp` margem inferior + `64dp` navbar + `16dp` gap + `56dp` FAB + `24dp` respiro extra).
- **Telas SEM FAB, apenas Navbar Flutuante (`Histórico`, `Detalhes da Comanda`, `Detalhes da Comanda Paga`):** `bottom = 112dp` (`16dp` margem inferior + `64dp` navbar + `32dp` respiro extra).
- **Garantia WCAG 2.1 AA Global:** 100% dos textos normais (≥ `4.5:1`), textos grandes (≥ `3.0:1`), ícones ativos/inativos, bordas de inputs, chips, badges, botões e estados desabilitados/selecionados devem cumprir WCAG 2.1 AA tanto no Tema Escuro quanto no Tema Claro — sem exceções.

---

## 4. Core Components & Updated Flows

### 4.1 Floating Pill Bottom Navigation Bar
- Centered stadium pill (`height: 64dp`, `margin: 16dp` horizontal, `16dp` above system gesture bar).
- Backed by a full-width bottom scrim gradient (`height: 112dp`, `bottomScrim` 100% at bottom → 0% at top) so scrolling cards fade cleanly behind the pill without visual collision.
- Contains the 3 tabs: **Amigos**, **Comandas**, **Histórico**.
- Active tab: solid `#5B4CCE` pill indicator with `#FCFEFF` icon + label. Inactive tabs: `onSurfaceVariant`.
- FAB (`56dp` circular, `#5B4CCE`, `+` icon) sits `16dp` above the floating pill navbar on the right (only on `Comandas` and `Amigos`).

### 4.2 Side Navigation Drawer (Menu Lateral)
- **Preserves existing order and typography:**
  1. *(NEW — First item at the top)* **Tema** section/row: clean toggle switch with a **Moon** icon (dark mode) and **Sun** icon (light mode) beside the switch.
  2. `HorizontalDivider`
  3. **Informações**: `i` badge + `Versão 1.0.3`, `© 2026 Covil`
  4. `HorizontalDivider`
  5. **Ajuda**: `?` badge + `Fale conosco`

### 4.3 Amigo "Eu" (Dono do Celular) — `FriendScreen`
- Dedicated top profile card using `surfaceSelfCard` with a `1px` `#5B4CCE` border.
- Left: `40dp` circular badge (`#5B4CCE` fill, white `Person` icon).
- Center: User's name (`16sp` SemiBold) on top, and `"Você"` directly below as the subtitle (`13sp` SemiBold, `#ABA1FF` on dark / `#5B4CCE` on light — WCAG AA verified). No `"Seu perfil"` text and no redundant pill tag next to the name.
- Right: Edit pencil icon button (`primaryTextOnDark` / `primary`). Never shows delete or overflow menu.

### 4.4 Grupos de Amigos — `FriendScreen` & `SelectFriendsBottomSheet`
- **Na tela de Amigos (`FriendScreen`):**
  - Below the `"Você"` profile card, a horizontal scrollable filter strip:
    - Pill chips: `Todos` (active by default — shows all friends, grouped and ungrouped), group chips (e.g. `Churrasco`, `Trabalho`, `Futebol`), and an outlined `+ Grupo` chip at the end.
  - Each friend card shows the friend's name and, when belonging to one or more groups, compact flat pill tag(s) with the group name (e.g. `Churrasco`). Friends without a group display cleanly without any tag.
- **No Bottom Sheet "Selecionar amigos" (`CheckDetailScreen`):**
  - Top bar: `"Selecionar amigos"` + `"Confirmar"` button.
  - Horizontal filter chips: `Todos`, `Churrasco`, `Trabalho`, `Futebol`.
  - When viewing `Todos` (or a specific group), a compact **"Grupos"** quick-add section shows group cards (e.g., `Churrasco · 4 amigos` with a `+ Adicionar grupo` action that adds all members of the group to the check at once).
  - Below it, **"Amigos"** lists individual available friends with checkboxes.
  - Inside the check (`CheckDetailScreen`), participants remain individual chips (`Arthur ×`, `Ana ×`, `Carlos ×`) — always removed one friend at a time.

### 4.5 Busca Geral — `HistoryScreen`
- Directly below the `"Histórico"` header: a single, clean pill-rounded search field (`height: 48dp`) with a leading `Search` magnifier icon and placeholder `"Buscar comanda, amigo, item ou valor"`.
- Searches across check names, participant names, item names, and monetary totals.
- History cards show check name, closing date (`CheckCircle` icon + date), participant summary, and total paid (`R$ 240,00`) cleanly aligned on the right.
