```ansi
════════════════════════════════════════ [35mERR_LIT_LST[m ════════════════════════════════════════
[31mError: Literal list with heterogeneous values.[m

At (UnresolvedTypesErrorTest.klass:256:45)

[39m  1║ [35mpackage [39mdummy
[39m243║ [35mservice [39mListedVoteResource [35mon [39mListedVote
[39m244║ [36m{
[39m252║     [36m/[39mmixedVotes
[39m253║         [32mGET
[39m254║         [36m{
[39m256║             [35mcriteria    [36m: [32mthis[36m.[39mdirection [35min [36m([39mVoteDirection[36m.[39mUP[36m, [34m"down"[36m)[36m;
[39m   ║ [31m                                            ^^^^^^^^^^^^^^^^^^^^^^^^^^
[39m258║         [36m}
[39m259║ [36m}
[m
[36mLocation:  [mUnresolvedTypesErrorTest.klass:256:45[m
[36mFile:      [mUnresolvedTypesErrorTest.klass[m
[36mLine:      [m256[m
[36mCharacter: [m45
═════════════════════════════════════════════════════════════════════════════════════════════
```
