```ansi
════════════════════════════════════════ [35mERR_MAP_JON[m ════════════════════════════════════════
[31mError: Relationship in association 'JoinedOnSeveralTables' joins on properties stored in several tables: [KeyedSuperClass.code, HeldNote.code2].[m

At (StorageErrorTest.klass:295:5)

[39m  1║ [35mpackage [39mexample
[39m291║ [35mclass [39mKeyedSuperClass
[39m292║     [35mabstract
[39m293║ [36m{
[39m295║     [39mcode[36m: [35mLong[36m?[36m;
[39m   ║ [31m    ^^^^
[39m296║ [36m}
[39m357║ [35mclass [39mHeldNote
[39m358║     [35mextends [39mKeyedSuperClass
[39m359║ [36m{
[39m360║     [39mcode2[36m: [35mLong[36m?[36m;
[39m   ║ [31m    ^^^^^
[39m361║ [36m}
[39m383║ [35massociation [39mJoinedOnSeveralTables
[39m384║ [36m{
[39m390║ [36m}
[m
[36mLocation:  [mStorageErrorTest.klass:295:5[m
[36mFile:      [mStorageErrorTest.klass[m
[36mLine:      [m295[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
