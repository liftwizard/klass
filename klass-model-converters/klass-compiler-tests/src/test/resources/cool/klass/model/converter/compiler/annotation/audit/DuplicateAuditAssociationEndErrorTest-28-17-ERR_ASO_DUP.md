```ansi
════════════════════════════════════════ [35mERR_ASO_DUP[m ════════════════════════════════════════
[31mError: Associations 'LastUpdatedBy' and 'LastUpdatedByDuplicate' join 'DummyClass' and 'User' with the same relationship.[m

At (DuplicateAuditAssociationEndErrorTest.klass:28:18)

[39m 1║ [35mpackage [39mcom[36m.[39merrors
[39m23║ [35massociation [39mLastUpdatedBy
[39m24║ [36m{
[39m25║     [39mdummyClassesLastUpdatedBy[36m: [39mDummyClass[36m[[34m0[36m..[34m*[36m][36m;
[39m26║     [39mlastUpdatedBy[36m: [39mUser[36m[[34m1[36m..[34m1[36m] [32mlastUpdatedBy[36m;
[39m28║     [35mrelationship [32mthis[36m.[39mlastUpdatedById [35m== [39mUser[36m.[39mid
[39m  ║ [31m                 ^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
[39m29║ [36m}
[39m39║ [35massociation [39mLastUpdatedByDuplicate
[39m40║ [36m{
[39m41║     [39mdummyClassesLastUpdatedByDuplicate[36m: [39mDummyClass[36m[[34m0[36m..[34m*[36m][36m;
[39m42║     [39mlastUpdatedByDuplicate[36m: [39mUser[36m[[34m1[36m..[34m1[36m] [32mlastUpdatedBy[36m;
[39m44║     [35mrelationship [32mthis[36m.[39mlastUpdatedById [35m== [39mUser[36m.[39mid
[39m  ║ [31m                 ^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
[39m45║ [36m}
[m
[36mLocation:  [mDuplicateAuditAssociationEndErrorTest.klass:28:18[m
[36mFile:      [mDuplicateAuditAssociationEndErrorTest.klass[m
[36mLine:      [m28[m
[36mCharacter: [m18
═════════════════════════════════════════════════════════════════════════════════════════════
```
