```ansi
════════════════════════════════════════ [35mERR_AUD_USR[m ════════════════════════════════════════
[31mError: Expected createdBy association end signature 'NotUserSignature.createdBy' to have user type, but was NotUserClass.[m

At (AuditAssociationTypeErrorTest.klass:88:16)

[39m 1║ [35mpackage [39mcom[36m.[39merrors
[39m86║ [35minterface [39mNotUserSignature
[39m87║ [36m{
[39m88║     [39mcreatedBy[36m: [39mNotUserClass[36m[[34m1[36m..[34m1[36m] [32mcreatedBy[36m;
[39m  ║ [31m               ^^^^^^^^^^^^       ^^^^^^^^^
[39m89║ [36m}
[m
[36mLocation:  [mAuditAssociationTypeErrorTest.klass:88:16[m
[36mFile:      [mAuditAssociationTypeErrorTest.klass[m
[36mLine:      [m88[m
[36mCharacter: [m16
═════════════════════════════════════════════════════════════════════════════════════════════
```
