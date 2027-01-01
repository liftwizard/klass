```ansi
════════════════════════════════════════ [35mERR_REF_INH[m ════════════════════════════════════════
[31mError: Comparing association end 'KeyedSuperClass.holder' with null is not supported yet because 'HeldNote' inherits it.[m

At (StorageErrorTest.klass:374:18)

[39m  1║ [35mpackage [39mexample
[39m357║ [35mclass [39mHeldNote
[39m   ║ [31m      [38;5;8m--------
[39m358║     [35mextends [39mKeyedSuperClass
[39m359║ [36m{
[39m361║ [36m}
[39m363║ [35massociation [39mSuperClassHasHolder
[39m364║ [36m{
[39m365║     [39mholder[36m: [39mJoinSource[36m[[34m0[36m..[34m1[36m][36m;
[39m366║     [39mheldNotes[36m: [39mKeyedSuperClass[36m[[34m0[36m..[34m*[36m][36m;
[39m367║ [36m}
[39m369║ [35massociation [39mInheritedReferenceIsNull
[39m370║ [36m{
[39m371║     [39minheritedOwner[36m: [39mJoinSource[36m[[34m0[36m..[34m1[36m][36m;
[39m372║     [39minheritedNotes[36m: [39mHeldNote[36m[[34m0[36m..[34m*[36m][36m;
[39m374║     [35mrelationship [39mHeldNote[36m.[39mholder [35m== [35mnull
[39m   ║ [31m                 ^^^^^^^^^^^^^^^
[39m375║ [36m}
[m
[36mLocation:  [mStorageErrorTest.klass:374:18[m
[36mFile:      [mStorageErrorTest.klass[m
[36mLine:      [m374[m
[36mCharacter: [m18
═════════════════════════════════════════════════════════════════════════════════════════════
```
