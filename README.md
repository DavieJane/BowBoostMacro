# BowBoost

Client-side Fabric mod for Minecraft 1.21.11 that aims and fires a bow boost shot. You do the movement.

## Install
Put these in your `mods` folder:
- `bowboost-1.2.0.jar`
- Fabric API for 1.21.11 (required)
- Mod Menu and its Placeholder API dependency (optional, for the settings screen)
- Sodium (optional)

Needs Fabric Loader 0.18.1 or newer and Java 21.

## Use
Hold a bow, have arrows, face the way you want to go and press **G**. The mod locks your aim, draws, fires and snaps your view back to level.
Then walk or sprint forward into the arrow. A Punch bow gives the boost.

Change the key, pitch and draw time through Mod Menu. Set Minecraft's **Use Item** control to Hold, not Toggle.
Many servers ban automation like this and you can be banned for using it.

## Build on GitHub
1. Create a repository and upload everything inside this folder, including the hidden `.github` folder.
2. Open the **Actions** tab. The `build` workflow runs on each push (or use **Run workflow**).
3. Open the finished run, scroll to **Artifacts** and download `bowboost-jar`.
4. Unzip it and use `bowboost-1.2.0.jar`.

If the run fails, the lines starting `error:` in the `gradle build` step show what to fix.

## Settings file
`config/bowboost.json`
