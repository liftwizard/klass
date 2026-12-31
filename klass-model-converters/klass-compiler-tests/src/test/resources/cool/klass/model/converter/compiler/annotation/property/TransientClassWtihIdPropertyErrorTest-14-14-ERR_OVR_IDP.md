```ansi
════════════════════════════════════════ [35mERR_OVR_IDP[m ════════════════════════════════════════
[31mError: 'id' properties may not be overridden. The property 'key' in class 'ConcreteSubClass' overrides the 'id' property in class 'AbstractSuperClass'.[m

At (TransientClassWtihIdPropertyErrorTest.klass:14:15)

[39m 1║ [35mpackage [39mexample
[39m 3║ [35mclass [39mAbstractSuperClass
[39m  ║ [31m      [38;5;8m------------------
[39m 4║     [35mabstract
[39m 5║ [36m{
[39m 6║     [39mkey[36m: [35mLong [32mid[36m;
[39m  ║ [31m              [38;5;8m--
[39m 8║ [36m}
[39m10║ [35mclass [39mConcreteSubClass
[39m11║     [35mextends [39mAbstractSuperClass
[39m  ║ [31m            [38;5;8m------------------
[39m12║     [32mtransient
[39m13║ [36m{
[39m14║     [39mkey[36m: [35mLong [32mid[36m;
[39m  ║ [31m              ^^
[39m15║ [36m}
[m
[36mLocation:  [mTransientClassWtihIdPropertyErrorTest.klass:14:15[m
[36mFile:      [mTransientClassWtihIdPropertyErrorTest.klass[m
[36mLine:      [m14[m
[36mCharacter: [m15
═════════════════════════════════════════════════════════════════════════════════════════════
```
