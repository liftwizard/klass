```ansi
════════════════════════════════════════ [35mERR_OWN_ONE[m ════════════════════════════════════════
[31mError: Association end 'ExampleType2.parent' is owned, but is on the to-one end of a many-to-one association.[m

At (ManyOwnsOneAssociationErrorTest.klass:26:32)

[39m 1║ [35mpackage [39mdummy
[39m23║ [35massociation [39mAssociation2
[39m24║ [36m{
[39m25║     [39mchildren[36m: [39mExampleType2[36m[[34m0[36m..[34m*[36m][36m;
[39m  ║ [31m                          ^^^^^^
[39m26║     [39mparent[36m: [39mExampleType2[36m[[34m0[36m..[34m1[36m] [32mowned[36m;
[39m  ║ [31m                        [38;5;8m------ [31m^^^^^
[39m29║ [36m}
[m
[36mLocation:  [mManyOwnsOneAssociationErrorTest.klass:26:32[m
[36mFile:      [mManyOwnsOneAssociationErrorTest.klass[m
[36mLine:      [m26[m
[36mCharacter: [m32
═════════════════════════════════════════════════════════════════════════════════════════════
```
