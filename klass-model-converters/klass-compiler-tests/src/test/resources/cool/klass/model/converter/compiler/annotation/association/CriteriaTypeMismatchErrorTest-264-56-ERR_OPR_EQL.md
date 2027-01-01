```ansi
════════════════════════════════════════ [35mERR_OPR_EQL[m ════════════════════════════════════════
[31mError: Operator '==' compares values of the same type, but property 'PostVote.direction' has type VoteDirection and literal 'Mood.HAPPY' has type Mood.[m

At (CriteriaTypeMismatchErrorTest.klass:264:57)

[39m  1║ [35mpackage [39mdummy
[39m251║ [35mclass [39mPostVote
[39m   ║ [31m      [38;5;8m--------
[39m252║ [36m{
[39m255║     [39mdirection[36m: [39mVoteDirection[36m;
[39m   ║ [31m    [38;5;8m---------  [31m^^^^^^^^^^^^^
[39m257║ [36m}
[39m259║ [35massociation [39mPostHasVotesWithLiteralOfAnotherEnumeration
[39m260║ [36m{
[39m261║     [39mmoodPost[36m: [39mPost[36m[[34m0[36m..[34m1[36m][36m;
[39m262║     [39mmoodVotes[36m: [39mPostVote[36m[[34m0[36m..[34m*[36m][36m;
[39m   ║ [31m               [38;5;8m--------
[39m264║     [35mrelationship [32mthis[36m.[39mid [35m== [39mPostVote[36m.[39mpostId [35m&& [39mPostVote[36m.[39mdirection [35m== [39mMood[36m.[39mHAPPY
[39m   ║ [31m                                                        [38;5;8m---------    [31m^^^^^^^^^^
[39m265║ [36m}
[m
[36mLocation:  [mCriteriaTypeMismatchErrorTest.klass:264:57[m
[36mFile:      [mCriteriaTypeMismatchErrorTest.klass[m
[36mLine:      [m264[m
[36mCharacter: [m57
═════════════════════════════════════════════════════════════════════════════════════════════
```
