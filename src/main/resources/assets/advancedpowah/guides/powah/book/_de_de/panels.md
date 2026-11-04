---
navigation:
  title: Mond- und Hybridpanel
  parent: index.md
  icon: advancedpowah:hybrid_panel
  position: 4
item_ids:
  - advancedpowah:lunar_panel
  - advancedpowah:hybrid_panel
---

# Mond- und Hybridpanel

- **Mondpanel:** erzeugt nachts **1.200 FE/t**, solange es den Himmel sieht.
- **Hybridpanel:** erzeugt bei Tag und Nacht **2.000 FE/t**, solange es den Himmel sieht. Das Wetter spielt keine Rolle.

Beide werden wie ein Solarpanel von unten angeschlossen und funktionieren nicht in Dimensionen ohne Himmel. Die Erzeugung lässt sich in der Config ändern (`machines.lunar_panel_generation`, `machines.hybrid_panel_generation`).

| | Kapazität | Max. Ein/Aus |
|---|---|---|
| <ItemLink id="advancedpowah:lunar_panel" /> | <powah:EnergyCapacity id="advancedpowah:lunar_panel" /> | <powah:EnergyMaxIO id="advancedpowah:lunar_panel" /> |
| <ItemLink id="advancedpowah:hybrid_panel" /> | <powah:EnergyCapacity id="advancedpowah:hybrid_panel" /> | <powah:EnergyMaxIO id="advancedpowah:hybrid_panel" /> |

<Row>
<RecipesFor id="advancedpowah:lunar_panel" />
<RecipesFor id="advancedpowah:hybrid_panel" />
</Row>
