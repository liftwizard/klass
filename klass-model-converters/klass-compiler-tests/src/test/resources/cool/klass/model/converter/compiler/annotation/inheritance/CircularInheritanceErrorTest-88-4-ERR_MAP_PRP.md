```ansi
════════════════════════════════════════ [35mERR_MAP_PRP[m ════════════════════════════════════════
[31mError: Relationship in association 'CircularParentHasChildren' joins on property 'CircularParent.derivedKey', which is not stored.[m

At (CircularInheritanceErrorTest.klass:88:5)

[39m  1║ [35mpackage [39mexample
[39m 84║ [35mclass [39mCircularParent
[39m 85║     [35mextends [39mConcreteClass1
[39m 86║ [36m{
[39m 88║     [39mderivedKey[36m: [35mLong [32mderived[36m;
[39m   ║ [31m    ^^^^^^^^^^
[39m 89║ [36m}
[39m 97║ [35massociation [39mCircularParentHasChildren
[39m 98║ [36m{
[39m103║ [36m}
[m
[36mLocation:  [mCircularInheritanceErrorTest.klass:88:5[m
[36mFile:      [mCircularInheritanceErrorTest.klass[m
[36mLine:      [m88[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
