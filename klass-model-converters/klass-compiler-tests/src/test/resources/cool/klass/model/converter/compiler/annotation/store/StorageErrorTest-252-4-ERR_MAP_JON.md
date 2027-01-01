```ansi
════════════════════════════════════════ [35mERR_MAP_JON[m ════════════════════════════════════════
[31mError: Relationship in association 'JoinedOnSeveralTables' joins on properties stored in several tables: [KeyedSuperClass.code, HeldNote.code2].[m

At (StorageErrorTest.klass:252:5)

[39m  1║ [35mpackage [39mexample
[39m248║ [35mclass [39mKeyedSuperClass
[39m249║     [35mabstract
[39m250║ [36m{
[39m252║     [39mcode[36m: [35mLong[36m?[36m;
[39m   ║ [31m    ^^^^
[39m253║ [36m}
[39m314║ [35mclass [39mHeldNote
[39m315║     [35mextends [39mKeyedSuperClass
[39m316║ [36m{
[39m317║     [39mcode2[36m: [35mLong[36m?[36m;
[39m   ║ [31m    ^^^^^
[39m318║ [36m}
[39m332║ [35massociation [39mJoinedOnSeveralTables
[39m333║ [36m{
[39m339║ [36m}
[m
[36mLocation:  [mStorageErrorTest.klass:252:5[m
[36mFile:      [mStorageErrorTest.klass[m
[36mLine:      [m252[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
