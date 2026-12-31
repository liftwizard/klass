```ansi
════════════════════════════════════════ [35mERR_OVR_IDP[m ════════════════════════════════════════
[31mError: 'id' properties may not be overridden. The property 'key' in class 'ConcreteGrandchildClass' overrides the 'id' property in class 'AbstractSuperClass'.[m

At (TransientClassWtihIdPropertyErrorTest.klass:28:15)

[39m 1║ [35mpackage [39mexample
[39m 3║ [35mclass [39mAbstractSuperClass
[39m  ║ [31m      [38;5;8m------------------
[39m 4║     [35mabstract
[39m 5║ [36m{
[39m 6║     [39mkey[36m: [35mLong [32mid[36m;
[39m  ║ [31m              [38;5;8m--
[39m 8║ [36m}
[39m17║ [35mclass [39mAbstractMiddleClass
[39m  ║ [31m      [38;5;8m-------------------
[39m18║     [35mabstract
[39m19║     [35mextends [39mAbstractSuperClass
[39m  ║ [31m            [38;5;8m------------------
[39m20║ [36m{
[39m22║ [36m}
[39m24║ [35mclass [39mConcreteGrandchildClass
[39m25║     [35mextends [39mAbstractMiddleClass
[39m  ║ [31m            [38;5;8m-------------------
[39m26║     [32mtransient
[39m27║ [36m{
[39m28║     [39mkey[36m: [35mLong [32mid[36m;
[39m  ║ [31m              ^^
[39m29║ [36m}
[m
[36mLocation:  [mTransientClassWtihIdPropertyErrorTest.klass:28:15[m
[36mFile:      [mTransientClassWtihIdPropertyErrorTest.klass[m
[36mLine:      [m28[m
[36mCharacter: [m15
═════════════════════════════════════════════════════════════════════════════════════════════
```
