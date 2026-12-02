# TACZ Body Follow Fix (Forge 1.20.1)

Build: push this folder to a GitHub repo -> Actions -> "build" -> download the artifact jar
(or run `gradle build` locally with Java 17 and Gradle 8.8). Put the jar in `mods/` next to TACZ.

## What it does
TACZ's third-person hold animation runs at the tail of HumanoidModel#setupAnim. Some of its animations
also rotate the torso to "head yaw + offset" and move the shoulders around it, so the torso turns
together with the head. This mod restores the body pose and the shoulder positions right after TACZ
runs. TACZ's arm/head rotations are kept.

## Test
1. Hold a TACZ gun, third person, turn the camera left/right while standing and while walking.
   Torso should now trail the head.
2. Crouch with the gun, strafe, walk backwards. Check legs.
3. If nothing changed: add `-Dtaczbodyfix.debug=true` to the JVM args, repeat, and send latest.log.
   A line "TACZ changed body/arm pose" means this fix is active for that gun.
   No such line while the bug is visible means the cause is elsewhere (e.g. Shoulder Surfing).
