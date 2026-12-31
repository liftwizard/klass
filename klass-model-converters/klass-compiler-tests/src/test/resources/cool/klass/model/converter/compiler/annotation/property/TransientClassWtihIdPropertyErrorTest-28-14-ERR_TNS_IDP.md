```ansi
════════════════════════════════════════ [35mERR_TNS_IDP[m ════════════════════════════════════════
[31mError: Transient class 'ConcreteGrandchildClass' may not have id properties.[m

At (TransientClassWtihIdPropertyErrorTest.klass:28:15)

[39m 1║ [35mpackage [39mexample
[39m24║ [35mclass [39mConcreteGrandchildClass
[39m25║     [35mextends [39mAbstractMiddleClass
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
