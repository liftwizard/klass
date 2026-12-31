```ansi
════════════════════════════════════════ [35mERR_VER_END[m ════════════════════════════════════════
[31mError: Expected version association end 'ExampleClass.notVersion' to have version type, but NotVersion has no version property.[m

At (VersionAssociationEndErrorTest.klass:16:17)

[39m 1║ [35mpackage [39mcom[36m.[39merrors
[39m13║ [35massociation [39mExampleClassHasVersion
[39m14║ [36m{
[39m15║     [39mexampleClass[36m: [39mExampleClass[36m[[34m1[36m..[34m1[36m][36m;
[39m16║     [39mnotVersion[36m: [39mNotVersion[36m[[34m1[36m..[34m1[36m] [32mversion[36m;
[39m  ║ [31m                ^^^^^^^^^^       ^^^^^^^
[39m19║ [36m}
[m
[36mLocation:  [mVersionAssociationEndErrorTest.klass:16:17[m
[36mFile:      [mVersionAssociationEndErrorTest.klass[m
[36mLine:      [m16[m
[36mCharacter: [m17
═════════════════════════════════════════════════════════════════════════════════════════════
```
