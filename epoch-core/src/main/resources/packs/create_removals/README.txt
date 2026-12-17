Epoch built-in data pack (registered in com.epoch.epochcore.disable.EpochDataPacks).
Always on, loaded above every mod, so files here win over the mods' own files.

pack.mcmeta "filter" -> hides Create files Epoch removes (recipes, advancements, the zinc ore
                       biome modifier). To bring something back, delete its name from the filter.
data/create/...      -> Create files Epoch changes:
  recipe/crushing/*                  crushing without Experience Nugget byproducts
  recipe/crafting/logistics/packager packager made with a wooden chest instead of a cardboard block
  recipe/crafting/kinetics/crushing_wheel, track,
  recipe/crafting/materials/precision_mechanism
                                     crafting-table recipes replacing the Mechanical Crafter / Deployer ones
  advancement/*                      advancements moved to a new parent because theirs was removed
