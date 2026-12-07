# Plug & Plant Farming
<img src="icon.png" alt="Plug & Plant Farming icon: a terracotta plug whose cable is a sprout" align="right" width="96">

A farm run helper that works with what you have and the plugins you already use. Bring whatever seeds and saplings
you've got: any herb seed goes in any herb patch, and allotments and flowers are tended for as long as your seeds
last. It plans herb runs and tree runs on top of RuneLite's own Time Tracking and Bank Tags plugins and the
Shortest Path plugin, so there's nothing to set up beyond picking what to bring.

## Works with
- **Time Tracking** (core, required): where patch states come from. Runs can't start without it.
- **Bank Tags** (core): filters the bank down to the run's items. Works alongside Bank Tag Layouts.
- **[Shortest Path](https://github.com/Skretzo/shortest-path)** (Plugin Hub, optional): routes between stops. Runs
  work without it, just without a drawn path.

The side panel says which of these are missing.

## Features
- **Runs of your own.** A herb run and a tree run are ready to go; pick one at the top of the side panel, or make
  your own with New. A run sets each kind of patch (herbs, flowers, allotments, trees, fruit trees, the special trees, hops,
  bushes, the exotic patches and compost bins) to "Visit for",
  "Tend while there" or off. The flower patches are those beside each herb patch, and Kastori's, which stands on
  its own. A location becomes a stop when a patch it visits for needs attention when the run
  starts, and patches it tends get done at the stops it makes anyway, while your seeds last. Each location can be
  left out, or have a kind of patch left out, such as the fruit tree at the Farming Guild, right from its card in
  the side panel; the run remembers it. Each stop is visited once, so a patch that turns ready later in the run
  doesn't send you back. Arrive somewhere whose patch needs work but wasn't predicted ready, and it joins the run;
  arrive where nothing needs doing, and the in-game box says how long the patch has left.
- **Any seed.** A patch needs a seed of its kind and the plugin doesn't care which. If you don't carry one for the
  next stop, Shortest Path routes you through a bank first. Seeds in a seed box count once the game has shown its
  contents.
- **Run options.** Each run also remembers whether to compost, pay gardeners, note produce, and bring graceful
  and volcanic ash. An allotment takes three seeds of one kind.
- **Note herbs.** With this option on, once the herb patch is replanted its last step is to use your herbs, grimy
  or clean, on the tool leprechaun, before going on to the next patch with room to spare. The leprechaun is
  highlighted along with the herbs in your inventory, and if a full inventory stops a harvest halfway, the
  leprechaun is highlighted then too. A separate option, "Note allotments & flowers", does the same for their
  produce; leave it off if it goes to the compost bin instead.
- **Tree runs.** Trees at Lumbridge, Varrock, Falador, Taverley, the Gnome Stronghold, Nemus Retreat and the
  Farming Guild, and fruit trees at the Gnome Stronghold, Tree Gnome Village, east of Catherby, Brimhaven, Lletya,
  Kastori and the Farming Guild. A watered seedling counts as a sapling, as it will have grown into one by the time you plant it.
  Each tree goes through checking its health, taking it down (chop it, or pay the gardener 200
  coins, or carry an axe), digging up the stump, planting any sapling of the right kind, and paying for protection.
  The checklist counts the payment for every sapling you carry, the bank filter shows the payments, and the
  gardener is highlighted from the moment the tree is in. Without the payment on you, the step is skipped and the
  tree goes unprotected.
- **Special trees.** Make a run that visits for any of these, alone or alongside other patches:
  - Hardwood trees on Fossil Island (three patches), at Locus Oasis and at Anglers' Retreat.
  - Calquats at Tai Bwo Wannai, Kastori and the Summer Shore.
  - Spirit trees at Port Sarim, Etceteria, Brimhaven, Hosidius and the Farming Guild. A run only goes to an empty
    spirit tree patch while your Farming level lets you plant another: one tree at 83, two at 88, three at 93,
    four at 96, and any number at 99.
  - Celastrus and redwood at the Farming Guild, and the crystal tree in Prifddinas.

  Patches you don't have the Farming level to plant in are left out. Calquats and spirit trees are cleared with a
  spade rather than taken down by the gardener. Celastrus bark and crystal shards are harvested with an axe. A
  crystal tree can't get diseased, so there is no payment for it. The spirit tree gardener wants 5 monkey nuts, a
  monkey bar and a ground tooth, and the checklist counts each.
- **Hops and bushes.** Hops north of Lumbridge, at McGrubor's Wood, Yanille, Entrana and Aldarin, and bushes at
  the Champions' Guild, Rimmington, south of Ardougne, Etceteria and the Farming Guild each get a row under Hops &
  bushes. A hops patch takes four seeds of hops or barley, or three of jute, flax, hemp or cotton, and each crop's
  gardener payment is counted from the seeds you carry. A bush goes through its health check like a tree, is then
  dug up with a spade (pick its berries first if you want them) and replanted; diseased bushes are pruned, and
  poison ivy needs no payment. A Farming Guild bush contract is planted on a run with bushes. Entrana's boat won't
  take most weapons or armour.
- **Exotic patches.** Mushrooms west of Canifis, belladonna at Draynor Manor and in Auburnvale, cacti in Al
  Kharid and the Farming Guild, giant seaweed underwater off Fossil Island, and coral at the Coral Nurseries beneath
  the Great Conch each get a row in the run's patch list, under Exotic, so a run can visit for them or tend them
  alongside other patches. A cactus or potato cactus goes through its health check like a tree, is then
  cleared with a spade (pick its spines or potatoes first if you want them) and replanted, and its gardener is
  paid 6 cadava berries for a cactus or 8 snape grass for a potato cactus. Mernia protects each seaweed patch for
  200 numulites, and Chet each coral nursery for 5 of the coral below it: giant seaweed for elkhorn, elkhorn coral
  for pillar and pillar coral for umbral. Coral can't be composted, and diseased coral is pruned. For the
  underwater patches the checklist asks for a medallion of the deep, or a fishbowl helmet and diving apparatus:
  needed at the Coral Nurseries, advised at the seaweed. The twelve vines of the Hosidius Vinery are planted after
  treating the soil with saltpetre, which the checklist asks for along with a gardening trowel; Gallow protects
  them for free, and they aren't composted. Mushrooms and belladonna can't be protected.
  Their seeds have a section of their own in the bank filter, and a Farming Guild contract for a cactus
  or potato cactus is planted on a run with cacti.
- **Compost bins.** The bins beside the herb patches, in Prifddinas, and the Farming Guild's big bin have a row of
  their own under Compost. "Visit for" makes a compost run: a bin is a stop once Time Tracking expects it to be
  ready to take from, or when it is full and waiting to be closed. "Tend while there" empties a ready bin at the
  stops the run makes anyway, while you carry empty buckets. At a bin the steps are Take compost, Fill bin and
  Close bin; filling is only a step while you carry weeds or allotment produce, so leave "Note allotments &
  flowers" off to compost them. The checklist asks for a bin's worth of empty buckets for each ready bin (15, or
  30 for the big bin), or a bottomless compost bucket, and the bank filter shows them.
- **Spellbook.** Each run can name the spellbook to be on for it. The checklist says whether you are on it, and a
  teleport spell from another spellbook only counts as its tablet, in the checklist and the bank filter alike.
- **Resurrect Crops.** With 78 Magic, a run can use the Arceuus spell on dead patches. "Remind me" says at a dead
  patch that the spell could save it and what it would take, and from then on shows its runes in the bank filter, so
  you can fetch them, change spellbook and come back. "Bring runes" asks for the runes and the Arceuus spellbook on
  every run, which suits runs of valuable crops, and a dead patch's step is then Resurrect while you can cast it.
  A failed cast clears the patch, which the run then replants; a crop brought back once can't be brought back
  again, and the run clears it instead once the game says so. Staves, combination runes and the rune pouch count
  towards the runes.
- **Step-by-step highlights.** During a run each patch that needs something gets a box in the colour of its next
  step: Harvest, Check health, Remove, Dig up, Clear, Resurrect, Cure or Prune, Rake, Compost, Plant, Pay or Note produce. The inventory items
  the patches you are at need next are highlighted in the same colour.
- **Checklist.** What to bring for the rest of the run, checked off against what you carry: seeds or saplings,
  payments, compost, tools and teleports. What is left to fetch comes first and what you have is tucked below.
  Tools and compost you keep with the tool leprechaun show as "At leprechaun", so you can pick them up there or take
  them from the bank. Spell runes count those in a rune pouch, combination runes, and an equipped staff or tome. The
  checklist is in the side panel, and in a box in the game while you are at a bank; away from one the box keeps to
  the steps at the stop you are at.
- **Wear to make room.** Run items in your inventory that you could wear in a free slot, such as a teleport cloak,
  graceful or an axe, are outlined in white while you pack for a run and during one.
- **Bank filter.** Opening the bank during a run shows only the run's items, in sections: everything that can be
  worn first, so you can take it and put it on before the rest, then equipment, seeds or saplings, gardener
  payments and teleports. A run with trees adds the seeds of its trees still on their way to becoming saplings,
  with plant pots, a trowel and watering cans. A button with the Farming icon at the top of the bank turns it on and off at any time;
  the "Bank button" setting hides it.
  Under "Bank filter items" at the bottom of the side panel you can list items to always show, in a section of
  their own, and items to never show, by name or item ID; * in a name matches any text, so "Ring of dueling*"
  covers every charge. This also covers new items the plugin doesn't know about yet.
- **Preferred teleports.** Pick what to bring for each location, shared by every run: any teleport item that goes
  there, one in particular, your house, a fairy ring, a spirit tree (for Anglers' Retreat), or nothing. Teleports are
  named after their item or spell; a spell with a tablet, such as Falador Teleport, is one choice that the tablet or
  the runes satisfy, and the bank filter shows both. House takes a house tablet, the Teleport to House runes or a
  Construction cape. During a run Shortest Path is limited to the teleport items you carry, so the route follows what
  you brought.
- **Stop order.** Each run picks how its next stop is chosen, at the top of its locations: whichever is quickest to
  reach from where you are (the default), the order of the OSRS Wiki's farming run guides, or your own order. In
  the guides' order, a run that visits for trees and herbs alike does the trees first, as they take longest to
  grow. With "My order", arrows on each location card move it earlier or later, and the cards show the order the
  run takes; a location with nothing to do is passed over.
- **Farming contracts.** If your Farming Guild contract is for a crop a run grows (a seed crop on a run with seed
  patches, a tree on one with trees) and the guild is on that run, the guild's patch is planned with the contract
  seed or sapling.
- **Farming Guild tiers.** Guild patches above your Farming level (boosts count) are left out.

During a run the panel follows it: finished stops shrink to a line each, the stop you are at or headed to shows each
patch's next step with the very next one marked, and the stops to come show how much is left to do there. If a stop
can't be finished, its "Skip stop" button leaves it out of the rest of the run.

## Limitations
- Patches you haven't visited since they last changed are as Time Tracking predicts them.
- A patch Time Tracking has never seen on your account is a stop on a run that visits for its kind, with a "Look at
  patch" step, so Time Tracking learns its state. Untick a location in its card if you can't get there.
- Routes to the underwater patches end where you go down: the rowboat's island off Fossil Island, as Shortest Path
  doesn't know the dive, and the steps at the end of the Great Conch's dock.
- Tree Gnome Village has no teleport item; pick the fairy ring, or let Shortest Path route there by spirit tree.
- Routes to Anglers' Retreat take the rowboat from Corsair Cove, which has to be built on the island first. The plugin
  doesn't check that it has been.
- Anima and hespori patches aren't part of a run.
- Time Tracking can't tell a vine patch treated with saltpetre from one that isn't, so the checklist asks for
  saltpetre for every vine to plant. A vine that has died once its grapes are picked isn't known to it either.
- The Coral Nurseries take Troubled Tortugans, which the plugin doesn't check, as with Locus Oasis and its quest.

## Development
Run a development client with the plugin loaded:

```bash
./gradlew run
```

Log in using the [Using Jagex Accounts](https://github.com/runelite/runelite/wiki/Using-Jagex-Accounts) instructions.
