```ansi
════════════════════════════════════════ [35mERR_DUP_PRP[m ════════════════════════════════════════
[31mError: Duplicate member: 'DuplicateDataTypeOwner.name'.[m

At (ProjectionOnAmbiguousReferencePropertyTest.klass:64:5)

[39m 1║ [35mpackage [39mdummy
[39m61║ [35mclass [39mDuplicateDataTypeOwner
[39m62║ [36m{
[39m64║     [39mname[36m: [35mString[36m;
[39m  ║ [31m    ^^^^
[39m65║     [39mname[36m: [35mString[36m;
[39m  ║ [31m    ^^^^
[39m66║ [36m}
[m
[36mLocation:  [mProjectionOnAmbiguousReferencePropertyTest.klass:64:5[m
[36mFile:      [mProjectionOnAmbiguousReferencePropertyTest.klass[m
[36mLine:      [m64[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
