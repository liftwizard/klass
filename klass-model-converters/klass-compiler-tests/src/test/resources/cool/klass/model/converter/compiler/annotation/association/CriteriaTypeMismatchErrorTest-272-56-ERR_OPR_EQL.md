```ansi
════════════════════════════════════════ [35mERR_OPR_EQL[m ════════════════════════════════════════
[31mError: Operator '==' compares values of the same type, but property 'PostVote.comment' has type String and literal 'VoteDirection.UP' has type VoteDirection.[m

At (CriteriaTypeMismatchErrorTest.klass:272:57)

[39m  1║ [35mpackage [39mdummy
[39m251║ [35mclass [39mPostVote
[39m   ║ [31m      [38;5;8m--------
[39m252║ [36m{
[39m256║     [39mcomment[36m: [35mString[36m;
[39m   ║ [31m    [38;5;8m-------  [31m^^^^^^
[39m257║ [36m}
[39m267║ [35massociation [39mPostHasVotesWithLiteralForString
[39m268║ [36m{
[39m269║     [39mcommentPost[36m: [39mPost[36m[[34m0[36m..[34m1[36m][36m;
[39m270║     [39mcommentVotes[36m: [39mPostVote[36m[[34m0[36m..[34m*[36m][36m;
[39m   ║ [31m                  [38;5;8m--------
[39m272║     [35mrelationship [32mthis[36m.[39mid [35m== [39mPostVote[36m.[39mpostId [35m&& [39mPostVote[36m.[39mcomment [35m== [39mVoteDirection[36m.[39mUP
[39m   ║ [31m                                                        [38;5;8m-------    [31m^^^^^^^^^^^^^^^^
[39m273║ [36m}
[m
[36mLocation:  [mCriteriaTypeMismatchErrorTest.klass:272:57[m
[36mFile:      [mCriteriaTypeMismatchErrorTest.klass[m
[36mLine:      [m272[m
[36mCharacter: [m57
═════════════════════════════════════════════════════════════════════════════════════════════
```
