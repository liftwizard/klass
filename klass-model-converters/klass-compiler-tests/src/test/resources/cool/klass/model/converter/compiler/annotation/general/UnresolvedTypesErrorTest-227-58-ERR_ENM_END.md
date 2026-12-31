```ansi
════════════════════════════════════════ [35mERR_ENM_END[m ════════════════════════════════════════
[31mError: Enumeration 'VoteDirection' has no association ends, so its literal must follow it directly, as in 'VoteDirection.UP'.[m

At (UnresolvedTypesErrorTest.klass:227:59)

[39m  1║ [35mpackage [39mdummy
[39m207║ [35mservice [39mVoteResource [35mon [39mVote
[39m208║ [36m{
[39m223║     [36m/[39mvotedUpVotes
[39m224║         [32mGET
[39m225║         [36m{
[39m227║             [35mcriteria    [36m: [32mthis[36m.[39mdirection [35m== [39mVoteDirection[36m.[39mvotes[36m.[39mUP[36m;
[39m   ║ [31m                                                          ^^^^^
[39m229║         [36m}
[39m230║ [36m}
[m
[36mLocation:  [mUnresolvedTypesErrorTest.klass:227:59[m
[36mFile:      [mUnresolvedTypesErrorTest.klass[m
[36mLine:      [m227[m
[36mCharacter: [m59
═════════════════════════════════════════════════════════════════════════════════════════════
```
