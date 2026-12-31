```ansi
════════════════════════════════════════ [35mERR_SYNTAX[m ════════════════════════════════════════
[31mError: Missing semi-colon after service order-by declaration.[m

At (MissingSemicolonServiceOrderBy.klass:10:9)

[39m 1║ [35mpackage [39mtest
[39m 3║ [35mservice [39mExampleResource [35mon [39mExample
[39m 4║ [36m{
[39m 6║         [32mGET
[39m 7║         [36m{
[39m 9║             [35morderBy     [36m: [32mthis[36m.[39mid [35mascending
[39m10║         [36m}
[39m  ║ [31m        ^
[39m11║ [36m}
[m
[36mLocation:  [mMissingSemicolonServiceOrderBy.klass:10:9[m
[36mFile:      [mMissingSemicolonServiceOrderBy.klass[m
[36mLine:      [m10[m
[36mCharacter: [m9
═════════════════════════════════════════════════════════════════════════════════════════════
```
