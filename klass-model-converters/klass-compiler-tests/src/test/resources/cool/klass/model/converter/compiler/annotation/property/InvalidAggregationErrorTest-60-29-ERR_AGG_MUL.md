```ansi
════════════════════════════════════════ [35mERR_AGG_MUL[m ════════════════════════════════════════
[31mError: Aggregation 'count' requires a to-many association end, but 'Vote.question' is to-one, with multiplicity [1..1].[m

At (InvalidAggregationErrorTest.klass:60:30)

[39m 1║ [35mpackage [39mcool[36m.[39mklass[36m.[39mmodel[36m.[39mconverter[36m.[39mcompiler[36m.[39mannotation[36m.[39mproperty
[39m57║ [35mclass [39mVote
[39m  ║ [31m      [38;5;8m----
[39m58║ [36m{
[39m60║     [39mtoOne[36m: [35mLong [36m{ [35mcount[36m([32mthis[36m.[39mquestion[36m) [36m}
[39m  ║ [31m                  ^^^^^      [38;5;8m--------
[39m61║ [36m}
[39m63║ [35massociation [39mQuestionHasVotes
[39m64║ [36m{
[39m65║     [39mquestion[36m: [39mQuestion[36m[[34m1[36m..[34m1[36m][36m;
[39m  ║ [31m    [38;5;8m--------          [31m^^^^^^
[39m66║     [39mvotes[36m: [39mVote[36m[[34m0[36m..[34m*[36m][36m;
[39m  ║ [31m           [38;5;8m----
[39m67║ [36m}
[m
[36mLocation:  [mInvalidAggregationErrorTest.klass:60:30[m
[36mFile:      [mInvalidAggregationErrorTest.klass[m
[36mLine:      [m60[m
[36mCharacter: [m30
═════════════════════════════════════════════════════════════════════════════════════════════
```
