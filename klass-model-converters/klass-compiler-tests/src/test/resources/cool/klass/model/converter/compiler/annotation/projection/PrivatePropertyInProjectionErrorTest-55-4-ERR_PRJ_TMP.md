```ansi
════════════════════════════════════════ [35mERR_PRJ_TMP[m ════════════════════════════════════════
[31mError: Projection 'ProjectionOnTemporalRange' includes temporal range property 'TemporalClass.system'.[m

At (PrivatePropertyInProjectionErrorTest.klass:55:5)

[39m 1║ [35mpackage [39mdummy
[39m46║ [35mclass [39mTemporalClass
[39m  ║ [31m      [38;5;8m-------------
[39m47║     [32msystemTemporal
[39m  ║ [31m    [32m^^^^^^^^^^^^^^
[39m48║ [36m{
[39m +║     [39msystem[36m: [35mTemporalRange[36m? [32msystem[36m;
[39m  ║ [31m    [38;5;8m++++++  [31m+++++++++++++
[39m50║ [36m}
[39m52║ [35mprojection [39mProjectionOnTemporalRange [35mon [39mTemporalClass
[39m  ║ [31m                                        [38;5;8m-------------
[39m53║ [36m{
[39m55║     [39msystem[36m: [34m"system"[36m,
[39m  ║ [31m    ^^^^^^
[39m56║ [36m}
[m
[36mLocation:  [mPrivatePropertyInProjectionErrorTest.klass:55:5[m
[36mFile:      [mPrivatePropertyInProjectionErrorTest.klass[m
[36mLine:      [m55[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
