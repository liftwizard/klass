```ansi
════════════════════════════════════════ [35mERR_AGG_MOD[m ════════════════════════════════════════
[31mError: Aggregate property 'ModifiedScoreboard.keyCount' may not have modifier 'key'.[m

At (InvalidAggregationErrorTest.klass:185:20)

[39m  1║ [35mpackage [39mcool[36m.[39mklass[36m.[39mmodel[36m.[39mconverter[36m.[39mcompiler[36m.[39mannotation[36m.[39mproperty
[39m182║ [35mclass [39mModifiedScoreboard
[39m183║ [36m{
[39m185║     [39mkeyCount[36m: [35mLong [32mkey [36m{ [35mcount[36m([32mthis[36m.[39mscores[36m) [36m}
[39m   ║ [31m                   ^^^ ^^^^^^^^^^^^^^^^^^^^^^
[39m187║ [36m}
[m
[36mLocation:  [mInvalidAggregationErrorTest.klass:185:20[m
[36mFile:      [mInvalidAggregationErrorTest.klass[m
[36mLine:      [m185[m
[36mCharacter: [m20
═════════════════════════════════════════════════════════════════════════════════════════════
```
