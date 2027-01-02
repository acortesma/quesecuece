---
name: quesecuece-docs
description: "Defines where each piece of quesecuece documentation lives and when it changes: current product rules, agreed but unbuilt stages, and technical decisions. Use it whenever app behavior changes or a product or technical decision is made, even if the user does not mention documentation. Trigger: implementing or changing a feature, agreeing a rule, planning a stage, editing docs/, or looking for a product rule."
metadata:
  version: "1.2"
---

# Quesecuece Docs

## Hard Rules

- Start from [`docs/README.md`](../../../docs/README.md) to find a rule or decision; add every new page to its table.
- Store each rule once, in the page of the household activity where the person notices it; link it from other pages. `vision.md` and `conceptos.md` may summarize a rule, without its details.
- Name `negocio/` pages after activities (`comprar.md`, `cocinar.md`), never after modules.
- Describe only behavior that works on `main` or in the current PR in `negocio/`; `conceptos.md` is the only page that can precede the code.
- Write each agreed rule or decision in its page as soon as the user agrees it, before continuing with the work; Engram and the conversation are never its only record.
- Update the documentation in the same PR as the behavior it describes.
- Replace outdated text; never keep it next to the new version.
- Ask the user before writing a product rule they have not agreed.

## Placement

| Content | Page |
|---------|------|
| Term used by 2+ activities | [`docs/negocio/conceptos.md`](../../../docs/negocio/conceptos.md) |
| Rule or flow that works | `docs/negocio/<actividad>.md` |
| Rule agreed and not built | `docs/etapas/<n>-<nombre>.md` |
| Product direction | [`docs/vision.md`](../../../docs/vision.md) |
| Stack, modules, code decisions | [`docs/tecnica/arquitectura.md`](../../../docs/tecnica/arquitectura.md) |
| Development flow, test strategy, environments | [`docs/tecnica/desarrollo.md`](../../../docs/tecnica/desarrollo.md) |
| Hosting, limits, accounts | [`docs/tecnica/infraestructura.md`](../../../docs/tecnica/infraestructura.md) |
| Pending task | GitHub issue |

## Implementing a stage rule

1. Move the rule from `docs/etapas/` to its activity page; create the page if it is the first rule.
2. Adjust the text to what was built.
3. Delete the stage document when nothing in it is pending, and remove the links to it.

## Activity page

Start with the activity as title, one sentence with what the person achieves, and `**Módulos:**` with the modules involved. Then these sections, omitting the empty ones:

| Section | Content |
|---------|---------|
| `## Términos` | Terms exclusive to this activity |
| `## Flujo` | Numbered steps from the person's point of view |
| `## Reglas` | One bullet per rule, grouped by topic |
