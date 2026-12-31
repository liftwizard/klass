```ansi
════════════════════════════════════════ [35mERR_TNS_IDP[m ════════════════════════════════════════
[31mError: Transient class 'ConcreteSubClass' may not have id properties.[m

At (TransientClassWtihIdPropertyErrorTest.klass:14:15)

[39m 1║ [35mpackage [39mexample
[39m10║ [35mclass [39mConcreteSubClass
[39m11║     [35mextends [39mAbstractSuperClass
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
