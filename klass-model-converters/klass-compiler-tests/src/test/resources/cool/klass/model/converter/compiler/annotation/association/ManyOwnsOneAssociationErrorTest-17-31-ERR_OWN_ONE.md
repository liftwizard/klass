```ansi
════════════════════════════════════════ [35mERR_OWN_ONE[m ════════════════════════════════════════
[31mError: Association end 'ExampleType1.parent' is owned, but is on the to-one end of a one-to-many association.[m

At (ManyOwnsOneAssociationErrorTest.klass:17:32)

[39m 1║ [35mpackage [39mdummy
[39m15║ [35massociation [39mAssociation1
[39m16║ [36m{
[39m17║     [39mparent[36m: [39mExampleType1[36m[[34m0[36m..[34m1[36m] [32mowned[36m;
[39m  ║ [31m                        [38;5;8m------ [31m^^^^^
[39m18║     [39mchildren[36m: [39mExampleType1[36m[[34m0[36m..[34m*[36m][36m;
[39m  ║ [31m                          ^^^^^^
[39m21║ [36m}
[m
[36mLocation:  [mManyOwnsOneAssociationErrorTest.klass:17:32[m
[36mFile:      [mManyOwnsOneAssociationErrorTest.klass[m
[36mLine:      [m17[m
[36mCharacter: [m32
═════════════════════════════════════════════════════════════════════════════════════════════
```
