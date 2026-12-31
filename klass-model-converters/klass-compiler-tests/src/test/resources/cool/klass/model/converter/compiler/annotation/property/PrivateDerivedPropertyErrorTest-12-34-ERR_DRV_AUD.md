```ansi
════════════════════════════════════════ [35mERR_DRV_AUD[m ════════════════════════════════════════
[31mError: Derived property 'ClassWithDerivedCreatedBy.createdById' may not be an audit property.[m

At (PrivateDerivedPropertyErrorTest.klass:12:35)

[39m 1║ [35mpackage [39mcool[36m.[39mklass[36m.[39mmodel[36m.[39mconverter[36m.[39mcompiler[36m.[39mannotation[36m.[39mproperty
[39m 9║ [35mclass [39mClassWithDerivedCreatedBy
[39m10║ [36m{
[39m12║     [39mcreatedById[36m: [35mString [32mcreatedBy [32mderived[36m;
[39m  ║ [31m                        ^^^^^^^^^ ^^^^^^^
[39m13║ [36m}
[m
[36mLocation:  [mPrivateDerivedPropertyErrorTest.klass:12:35[m
[36mFile:      [mPrivateDerivedPropertyErrorTest.klass[m
[36mLine:      [m12[m
[36mCharacter: [m35
═════════════════════════════════════════════════════════════════════════════════════════════
```
