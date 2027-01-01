```ansi
════════════════════════════════════════ [35mERR_FOR_KEY[m ════════════════════════════════════════
[31mError: Foreign key 'SameClassSource.targetId' matches different keys: 'CompoundTarget.firstId' and 'CompoundTarget.secondId'. Give each key its own foreign key property.[m

At (ForeignKeyMatchingDifferentKeysErrorTest.klass:264:23)

[39m  1║ [35mpackage [39mdummy
[39m247║ [35mclass [39mCompoundTarget
[39m   ║ [31m      [38;5;8m--------------
[39m248║ [36m{
[39m249║     [39mfirstId [36m: [35mLong [32mkey[36m;
[39m   ║ [31m    [38;5;8m-------        [31m^^^
[39m250║     [39msecondId[36m: [35mLong [32mkey[36m;
[39m   ║ [31m    [38;5;8m--------       [31m^^^
[39m251║ [36m}
[39m253║ [35mclass [39mSameClassSource
[39m   ║ [31m      [38;5;8m---------------
[39m254║ [36m{
[39m256║     [39mtargetId[36m: [35mLong [32mprivate[36m;
[39m   ║ [31m    [38;5;8m--------
[39m257║ [36m}
[39m259║ [35massociation [39mSameClassSourceHasCompoundTarget
[39m260║ [36m{
[39m261║     [39msameClassSources[36m: [39mSameClassSource[36m[[34m0[36m..[34m*[36m][36m;
[39m   ║ [31m                      [38;5;8m---------------
[39m262║     [39mcompoundTarget  [36m: [39mCompoundTarget[36m[[34m1[36m..[34m1[36m][36m;
[39m   ║ [31m                      [38;5;8m--------------
[39m264║     [35mrelationship [32mthis[36m.[39mtargetId [35m== [39mCompoundTarget[36m.[39mfirstId [35m&& [32mthis[36m.[39mtargetId [35m== [39mCompoundTarget[36m.[39msecondId
[39m   ║ [31m                      ^^^^^^^^                   [38;5;8m-------         [31m^^^^^^^^                   [38;5;8m--------
[39m265║ [36m}
[m
[36mLocation:  [mForeignKeyMatchingDifferentKeysErrorTest.klass:264:23[m
[36mFile:      [mForeignKeyMatchingDifferentKeysErrorTest.klass[m
[36mLine:      [m264[m
[36mCharacter: [m23
═════════════════════════════════════════════════════════════════════════════════════════════
```
