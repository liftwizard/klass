```ansi
════════════════════════════════════════ [35mERR_FOR_PRT[m ════════════════════════════════════════
[31mError: Association end 'SomeForeignKeyInKeySource.someForeignKeyTarget' has foreign keys [SomeForeignKeyInKeySource.compoundTargetFirstId] that are part of the key and foreign keys [SomeForeignKeyInKeySource.compoundTargetSecondId] that are not. The foreign keys of an association end must either all be part of the key, or none of them.[m

At (InvalidModifierErrorTest.klass:127:23)

[39m  1║ [35mpackage [39mtest
[39m116║ [35mclass [39mSomeForeignKeyInKeySource
[39m   ║ [31m      [38;5;8m-------------------------
[39m117║ [36m{
[39m118║     [39mcompoundTargetFirstId[36m: [35mLong [32mkey [32mprivate[36m;
[39m   ║ [31m    [38;5;8m---------------------       ---
[39m119║     [39mcompoundTargetSecondId[36m: [35mLong [32mprivate[36m;
[39m   ║ [31m    [38;5;8m----------------------
[39m120║ [36m}
[39m122║ [35massociation [39mSomeForeignKeyInKey
[39m123║ [36m{
[39m124║     [39msomeForeignKeySources[36m: [39mSomeForeignKeyInKeySource[36m[[34m0[36m..[34m*[36m][36m;
[39m   ║ [31m                           [38;5;8m-------------------------
[39m125║     [39msomeForeignKeyTarget[36m: [39mCompoundKeyTarget[36m[[34m1[36m..[34m1[36m][36m;
[39m127║     [35mrelationship [32mthis[36m.[39mcompoundTargetFirstId [35m== [39mCompoundKeyTarget[36m.[39mfirstId
[39m   ║ [31m                      ^^^^^^^^^^^^^^^^^^^^^
[39m128║             [35m&& [32mthis[36m.[39mcompoundTargetSecondId [35m== [39mCompoundKeyTarget[36m.[39msecondId
[39m   ║ [31m                    ^^^^^^^^^^^^^^^^^^^^^^
[39m129║ [36m}
[m
[36mLocation:  [mInvalidModifierErrorTest.klass:127:23[m
[36mFile:      [mInvalidModifierErrorTest.klass[m
[36mLine:      [m127[m
[36mCharacter: [m23
═════════════════════════════════════════════════════════════════════════════════════════════
```
