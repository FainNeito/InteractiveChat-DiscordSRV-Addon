# Discord item names on 2026.1.4.0

The Maven reactor targets the older fork. For SMP, run this separate compatibility build from the repository root with JDK 25 and PowerShell 7.4 or newer.

    ./compat/relay-2026.1.4.0/build.ps1 addon.jar ic.jar asm.jar candidate.jar spigot.jar

Use the official InteractiveChatDiscordSrvAddon 2026.1.4.0, InteractiveChat 2026.1.4.0 (stock or Enthusia), ASM 9.9.1 and Spigot API 1.20.6 (see workflow for exact snapshot). See the presentation workflow for download links. The build checks all input hashes, requires eight distinct hooks, and executes item-name proofs against the packaged formatter.

The two listener paths render the last balanced square-bracket label in a translated or untranslated death message. Custom death formats without a bracketed weapon are outside this convention. Item shares and embed names use the text formatter. Tooltip images additionally resolve Nexo glyphs. The patch leaves inventory contents and saved names alone.

Before rollout check Discord with a named weapon in a normal share and a death. Confirm clean text, color and bold styling in the image, and the unchanged original item. To roll back, restore the original addon during a maintenance window.

SMP requires EnthusiaStaff for public player visibility. Both slash and legacy rosters filter before counting or rendering, and player info masks online status. Missing Staff or visibility service suppresses public online results. After startup, compare both lists and counts with a visible and a vanished account, then unvanish and repeat. Verify the Discord resource pack renders guild glyphs and RoseChat selects badges by LuckPerms primarygroup metadata.
