```ansi
════════════════════════════════════════ [35mERR_MEM_KND[m ════════════════════════════════════════
[31mError: Class 'SubClassWithAssociationEndNamedInBothParents' has members named 'sharedDataTypeProperty' of different kinds: association end 'SubClassWithAssociationEndNamedInBothParents.sharedDataTypeProperty', inherited data type property 'SuperClassWithSharedDataTypeProperty.sharedDataTypeProperty' and inherited data type property 'InterfaceWithSharedDataTypeProperty.sharedDataTypeProperty'.[m

At (InvalidOverridesErrorTest.klass:235:5)

[39m  1║ [35mpackage [39mexample
[39m213║ [35mclass [39mSuperClassWithSharedDataTypeProperty
[39m   ║ [31m      [38;5;8m------------------------------------
[39m214║     [35mabstract
[39m215║ [36m{
[39m217║     [39msharedDataTypeProperty[36m: [35mString[36m;
[39m   ║ [31m    ^^^^^^^^^^^^^^^^^^^^^^
[39m218║ [36m}
[39m220║ [35minterface [39mInterfaceWithSharedDataTypeProperty
[39m   ║ [31m          [38;5;8m-----------------------------------
[39m221║ [36m{
[39m222║     [39msharedDataTypeProperty[36m: [35mString[36m;
[39m   ║ [31m    ^^^^^^^^^^^^^^^^^^^^^^
[39m223║ [36m}
[39m225║ [35mclass [39mSubClassWithAssociationEndNamedInBothParents
[39m   ║ [31m      [38;5;8m--------------------------------------------
[39m226║     [35mextends [39mSuperClassWithSharedDataTypeProperty
[39m   ║ [31m            [38;5;8m------------------------------------
[39m227║     [35mimplements [39mInterfaceWithSharedDataTypeProperty
[39m   ║ [31m               [38;5;8m-----------------------------------
[39m228║ [36m{
[39m230║ [36m}
[39m232║ [35massociation [39mSubClassWithAssociationEndNamedInBothParentsHasSharedDataTypeProperty
[39m233║ [36m{
[39m234║     [39msubClassesWithAssociationEndNamedInBothParents[36m: [39mSubClassWithAssociationEndNamedInBothParents[36m[[34m0[36m..[34m*[36m][36m;
[39m   ║ [31m                                                    [38;5;8m--------------------------------------------
[39m235║     [39msharedDataTypeProperty[36m: [39mTarget[36m[[34m1[36m..[34m1[36m][36m;
[39m   ║ [31m    ^^^^^^^^^^^^^^^^^^^^^^
[39m238║ [36m}
[m
[36mLocation:  [mInvalidOverridesErrorTest.klass:235:5[m
[36mFile:      [mInvalidOverridesErrorTest.klass[m
[36mLine:      [m235[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
