```ansi
════════════════════════════════════════ [35mERR_ASO_MUL[m ════════════════════════════════════════
[31mError: Reference property 'source: DummyClass[2..3]' has invalid multiplicity. Expected one of [0..1], [1..1], [0..*], [1..*].[m

At (InvalidMultiplicityErrorTest.klass:10:23)

[39m 1║ [35mpackage [39mdummy
[39m 8║ [35massociation [39mDummyAssociation
[39m 9║ [36m{
[39m10║     [39msource[36m: [39mDummyClass[36m[[34m2[36m..[34m3[36m][36m;
[39m  ║ [31m                      ^^^^^^
[39m11║     [39mtarget[36m: [39mDummyClass[36m[[34m4[36m..[34m5[36m][36m;
[39m14║ [36m}
[m
[36mLocation:  [mInvalidMultiplicityErrorTest.klass:10:23[m
[36mFile:      [mInvalidMultiplicityErrorTest.klass[m
[36mLine:      [m10[m
[36mCharacter: [m23
═════════════════════════════════════════════════════════════════════════════════════════════
```
