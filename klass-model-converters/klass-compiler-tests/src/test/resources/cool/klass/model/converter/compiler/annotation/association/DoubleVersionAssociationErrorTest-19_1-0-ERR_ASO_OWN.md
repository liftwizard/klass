```ansi
════════════════════════════════════════ [35mERR_ASO_OWN[m ════════════════════════════════════════
[31mError: Both association ends are owned in 'DoubleVersionAssociation'. At most one end may be owned.[m

At (DoubleVersionAssociationErrorTest.klass:19:33)

[39m 1║ [35mpackage [39mdummy
[39m17║ [35massociation [39mDoubleVersionAssociation
[39m18║ [36m{
[39m19║     [39msource[36m: [39mExampleSource[36m[[34m1[36m..[34m1[36m] [32mversion [32mowned[36m;
[39m  ║ [31m                                [32m^^^^^^^[31m +++++
[39m20║     [39mtarget[36m: [39mExampleTarget[36m[[34m1[36m..[34m1[36m] [32mversion [32mowned[36m;
[39m  ║ [31m                                [32m^^^^^^^[31m +++++
[39m23║ [36m}
[m
[36mLocation:  [mDoubleVersionAssociationErrorTest.klass:19:33[m
[36mFile:      [mDoubleVersionAssociationErrorTest.klass[m
[36mLine:      [m19[m
[36mCharacter: [m33
═════════════════════════════════════════════════════════════════════════════════════════════
```
