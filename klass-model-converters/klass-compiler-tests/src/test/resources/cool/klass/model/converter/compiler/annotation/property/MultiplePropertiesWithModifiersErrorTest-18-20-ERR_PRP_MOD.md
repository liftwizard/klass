```ansi
════════════════════════════════════════ [35mERR_PRP_MOD[m ════════════════════════════════════════
[31mError: Multiple properties on 'User' with modifiers [key, userId].[m

At (MultiplePropertiesWithModifiersErrorTest.klass:18:21)

[39m 1║ [35mpackage [39mexample
[39m16║ [35muser [39mUser
[39m17║ [36m{
[39m18║     [39muserId1[36m: [35mString [32mkey [32muserId [32mmaximumLength[36m([34m256[36m)[36m;
[39m  ║ [31m                    ^^^ ^^^^^^
[39m19║     [39muserId2[36m: [35mString [32mkey [32muserId [32mmaximumLength[36m([34m256[36m)[36m;
[39m  ║ [31m                    ^^^ ^^^^^^
[39m20║ [36m}
[m
[36mLocation:  [mMultiplePropertiesWithModifiersErrorTest.klass:18:21[m
[36mFile:      [mMultiplePropertiesWithModifiersErrorTest.klass[m
[36mLine:      [m18[m
[36mCharacter: [m21
═════════════════════════════════════════════════════════════════════════════════════════════
```
