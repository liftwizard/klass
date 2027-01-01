grammar Klass;

import KlassLexerRules;

compilationUnit: packageDeclaration topLevelDeclaration* EOF;
urlParameterDeclarationEOF: urlParameterDeclaration EOF;

packageDeclaration: 'package' packageName;

packageName
    :    identifier
    |    packageName '.' identifier
    ;

topLevelDeclaration
    : interfaceDeclaration
    | classDeclaration
    | enumerationDeclaration
    | associationDeclaration
    | projectionDeclaration
    | serviceGroupDeclaration
    | tableDeclaration
    | classMapDeclaration
    | associationMapDeclaration
    ;

// TODO: Consider splitting separate interfaceModifiers from classifierModifiers
// interface
interfaceDeclaration: interfaceHeader interfaceBlock;
interfaceHeader : interfaceKeyword identifier implementsDeclaration? classifierModifier* ;
interfaceKeyword: 'interface';
interfaceBlock: '{' interfaceBody '}';
interfaceBody: interfaceMember*;

// class
classDeclaration: classHeader classBlock;
classHeader : classOrUser identifier abstractDeclaration? extendsDeclaration? implementsDeclaration? classServiceModifier* classifierModifier* ;
classOrUser: 'class' | 'user';
classServiceModifier: serviceCategoryModifier ('(' projectionReference ')')?;
serviceCategoryModifier: 'read' | 'write' | 'create' | 'update' | 'delete';
classBlock: '{' classBody '}';
classBody: classMember*;

// inheritance
abstractDeclaration: 'abstract';
extendsDeclaration: 'extends' classReference;
implementsDeclaration: 'implements' interfaceReference (',' interfaceReference)*;

// enumeration
enumerationDeclaration: 'enumeration' identifier enumerationBlock;
enumerationBlock: '{' enumerationBody '}';
enumerationBody: enumerationLiteral*;
enumerationLiteral: identifier ('(' enumerationPrettyName ')')? ',';
enumerationPrettyName: StringLiteral;

// association
associationDeclaration: 'association' identifier associationBlock;
associationBlock: '{' associationBody '}';
associationBody: (associationEnd associationEnd?)? relationship? ;
associationEnd
    : identifier ':' classReference multiplicity (associationEndModifier | displayModifier)* orderByDeclaration? ';'
    | identifier ':' classReference multiplicity (associationEndModifier | displayModifier)* orderByDeclaration? {notifyErrorListeners("Missing semi-colon after association end declaration.");};
associationEndSignature: identifier ':' classifierReference multiplicity (associationEndModifier | displayModifier)* ';';
relationship: 'relationship' criteriaExpression;

// store
tableDeclaration: 'table' identifier tableModifier* tableBlock;
tableModifier: 'systemTemporal' | 'external';
tableBlock: '{' tableBody '}';
tableBody: columnDeclaration*;
columnDeclaration: identifier ':' (primitiveType | enumerationReference) columnOptionalMarker? columnModifier* columnMaxLength? end=';'?
    {if ($end == null) notifyErrorListeners("Missing semi-colon after column declaration.");};
columnOptionalMarker: '?';
columnModifier: 'key';
columnMaxLength: maxLengthValidationKeyword integerValidationParameter;

// mapping
classMapDeclaration: 'map' 'class' classReference 'to' tableReference classMapBlock;
classMapBlock: '{' classMapBody '}';
classMapBody: joinDeclaration? propertyMap*;
propertyMap: dataTypePropertyReference ':' columnReference end=';'?
    {if ($end == null) notifyErrorListeners("Missing semi-colon after property mapping.");};
associationMapDeclaration: 'map' 'association' associationReference associationMapBlock;
associationMapBlock: '{' associationMapBody '}';
associationMapBody: joinDeclaration*;
joinDeclaration: 'join' columnEquality ('&&' columnEquality)* end=';'?
    {if ($end == null) notifyErrorListeners("Missing semi-colon after join.");};
columnEquality: source=tableColumnReference '==' target=tableColumnReference;
tableColumnReference: tableReference '.' columnReference;

// projection
projectionDeclaration: 'projection' identifier (parameterDeclarationList)? 'on' classifierReference projectionBlock;
projectionBlock: '{' projectionBody '}';
projectionBody: projectionMember*;
projectionMember: projectionPrimitiveMember | projectionReferenceProperty | projectionParameterizedProperty | projectionProjectionReference;
// TODO: Rename projectionPrimitiveMember --> projectionDataTypeMember
projectionPrimitiveMember: (classifierReference '.')? dataTypePropertyReference ':' header ',';
projectionReferenceProperty: (classifierReference '.')? referencePropertyReference ':' projectionBlock ',';
projectionProjectionReference: (classifierReference '.')? referencePropertyReference ':' projectionReference ',';
projectionParameterizedProperty: (classifierReference '.')? parameterizedPropertyReference argumentList ':' projectionBlock ',';
header: StringLiteral;

// service
serviceGroupDeclaration: 'service' identifier 'on' classReference serviceGroupBlock;
serviceGroupBlock : '{' serviceGroupBody '}' ;
serviceGroupBody: urlDeclaration*;
// url
urlDeclaration: url serviceDeclaration+;
url: urlPathSegment+ '/'? queryParameterList?;
urlPathSegment: '/' (urlConstant | urlParameterDeclaration);
urlConstant: identifier | UrlIdentifier;
queryParameterList: '?' urlParameterDeclaration ('&' urlParameterDeclaration)*;
urlParameterDeclaration: '{' parameterDeclaration '}';
// service
serviceDeclaration: verb serviceBlock;
serviceBlock : '{' serviceBody '}' ;
serviceBody: serviceMultiplicityDeclaration? serviceCriteriaDeclaration* serviceProjectionDispatch? serviceOrderByDeclaration? ;
serviceMultiplicityDeclaration: 'multiplicity' ':' serviceMultiplicity ';'
    | 'multiplicity' ':' serviceMultiplicity {notifyErrorListeners("Missing semi-colon after service multiplicity declaration.");};
serviceMultiplicity: one='one' | many='many';
serviceCriteriaDeclaration: serviceCriteriaKeyword ':' criteriaExpression ';'
    | serviceCriteriaKeyword ':' criteriaExpression {notifyErrorListeners("Missing semi-colon after service criteria declaration.");};
// TODO: Optional criteria
serviceCriteriaKeyword: 'criteria' | 'authorize' | 'validate' | 'conflict';
serviceProjectionDispatch: 'projection' ':' projectionReference argumentList? ';'
    | 'projection' ':' projectionReference argumentList? {notifyErrorListeners("Missing semi-colon after service projection dispatch.");};
serviceOrderByDeclaration: orderByDeclaration ';'
    | orderByDeclaration {notifyErrorListeners("Missing semi-colon after service order-by declaration.");};
verb: 'GET' | 'POST' | 'PUT' | 'PATCH' | 'DELETE';

// member
interfaceMember: dataTypeProperty | parameterizedPropertySignature | associationEndSignature;
classMember: dataTypeProperty | parameterizedProperty | associationEndSignature;
dataTypeProperty: primitiveProperty | enumerationProperty;
primitiveProperty: identifier ':' primitiveType optionalMarker? (dataTypePropertyModifier | objectStorageModifier | dataTypePropertyValidation)* (aggregation | end=';')?
    {if ($aggregation.ctx == null && $end == null) notifyErrorListeners("Missing semi-colon after primitive property declaration.");};
enumerationProperty: identifier ':' enumerationReference optionalMarker? (dataTypePropertyModifier | objectStorageModifier | dataTypePropertyValidation)* (aggregation | end=';')?
    {if ($aggregation.ctx == null && $end == null) notifyErrorListeners("Missing semi-colon after enumeration property declaration.");};
parameterizedProperty: identifier '(' (parameterDeclaration (',' parameterDeclaration)*)? ')' ':' classReference multiplicity parameterizedPropertyModifier* orderByDeclaration? '{' criteriaExpression '}';
parameterizedPropertySignature: identifier '(' (parameterDeclaration (',' parameterDeclaration)*)? ')' ':' classifierReference multiplicity parameterizedPropertyModifier* ';';
optionalMarker: '?';

// aggregate property computed by the database from the rows of a to-many association end
aggregation: '{' aggregateFunction '(' 'this' '.' associationEndReference ('.' dataTypePropertyReference)? ')' '}';
aggregateFunction: 'count' | 'exists' | 'notExists' | 'sum' | 'average' | 'min' | 'max';

dataTypePropertyValidation
    : minLengthValidation
    | maxLengthValidation
    | minValidation
    | maxValidation
    ;

minLengthValidation: minLengthValidationKeyword integerValidationParameter;
maxLengthValidation: maxLengthValidationKeyword integerValidationParameter;
minValidation: minValidationKeyword integerValidationParameter;
maxValidation: maxValidationKeyword integerValidationParameter;

integerValidationParameter : '(' integerLiteral ')' ;

minLengthValidationKeyword : ('minLength' | 'minimumLength') ;
maxLengthValidationKeyword : ('maxLength' | 'maximumLength') ;
minValidationKeyword : ('min' | 'minimum') ;
maxValidationKeyword : ('max' | 'maximum') ;

// parameter
parameterDeclaration: primitiveParameterDeclaration | enumerationParameterDeclaration | invalidParameterDeclaration;
primitiveParameterDeclaration: identifier ':' primitiveType multiplicity parameterModifier*;
enumerationParameterDeclaration: identifier ':' enumerationReference multiplicity parameterModifier*;
invalidParameterDeclaration: identifier {notifyErrorListeners("Missing type after parameter declaration.");};
parameterDeclarationList: '(' parameterDeclaration (',' parameterDeclaration)* ')';

// argument
argumentList: '(' (argument (',' argument)*)? ')';
argument
    : literal
    | literalList
    | nativeLiteral
    | parameterReference
    ;

// multiplicity
multiplicity: '[' multiplicityBody ']';
multiplicityBody: lowerBound=IntegerLiteral '..' upperBound=(IntegerLiteral | '*');

primitiveType: 'Boolean' | 'Integer' | 'Long' | 'Double' | 'Float' | 'String' | 'Instant' | 'LocalDate' | 'TemporalInstant' | 'TemporalRange';

// modifiers
classifierModifier: 'systemTemporal' | 'validTemporal' | 'bitemporal' | 'versioned' | 'audited' | 'transient'
    | ( Identifier
      | 'package'
      | 'enumeration' | 'interface' | 'class' | 'association' | 'projection' | 'service' | 'user'
      | 'abstract' | 'extends' | 'implements'
      | 'native'
      | 'relationship' | 'table' | 'map' | 'join' | 'external'
      | 'multiplicity' | 'orderBy'
      | aggregateFunction
      | 'criteria' | 'authorize' | 'validate' | 'conflict'
      | 'key' | 'private' | 'userId' | 'id' | 'valid' | 'system' | 'from' | 'to' | 'createdBy' | 'createdOn' | 'lastUpdatedBy' | 'version' | 'derived' | 'objectStorage'
      | 'owned' | 'display' | 'final'
      | 'GET' | 'POST' | 'PUT' | 'PATCH' | 'DELETE'
      | serviceCategoryModifier
      | inOperator | stringOperator
      ) {notifyErrorListeners(_input.LT(-1), "Unrecognized Classifier modifier: " + _input.LT(-1).getText(), null);};
dataTypePropertyModifier: 'id' | 'key' | 'valid' | 'system' | 'from' | 'to' | 'version' | 'createdBy' | 'createdOn' | 'lastUpdatedBy' | 'userId' | 'derived' | 'final' | 'private'
    | ( Identifier
      | 'package'
      | 'enumeration' | 'interface' | 'class' | 'association' | 'projection' | 'service' | 'user'
      | 'abstract' | 'extends' | 'implements'
      | 'native'
      | 'relationship' | 'table' | 'map' | 'join' | 'external'
      | 'multiplicity' | 'orderBy'
      | aggregateFunction
      | 'criteria' | 'authorize' | 'validate' | 'conflict'
      | 'systemTemporal' | 'validTemporal' | 'bitemporal' | 'versioned' | 'audited' | 'transient'
      | 'owned' | 'display'
      | 'GET' | 'POST' | 'PUT' | 'PATCH' | 'DELETE'
      | serviceCategoryModifier
      | inOperator | stringOperator
      ) {notifyErrorListeners(_input.LT(-1), "Unrecognized DataTypeProperty modifier: " + _input.LT(-1).getText(), null);};
// content stored outside the database under the digest held in another property of the same class
objectStorageModifier: objectStorageKeyword '(' thisMemberReferencePath ',' digestAlgorithm ')'
    | objectStorageKeyword ('(' digestAlgorithm? ')')? {notifyErrorListeners($start, "objectStorage needs its digest property and algorithm in parentheses, for example objectStorage(this.digest, \"algorithm\").", null);};
objectStorageKeyword: 'objectStorage';
digestAlgorithm: StringLiteral;
associationEndModifier: 'owned' | 'version' | 'createdBy' | 'lastUpdatedBy' | 'final' | 'private'
    | ( Identifier
      | 'package'
      | 'enumeration' | 'interface' | 'class' | 'association' | 'projection' | 'service' | 'user'
      | 'abstract' | 'extends' | 'implements'
      | 'native'
      | 'relationship' | 'table' | 'map' | 'join' | 'external'
      | 'multiplicity' | 'orderBy'
      | aggregateFunction
      | 'criteria' | 'authorize' | 'validate' | 'conflict'
      | 'systemTemporal' | 'validTemporal' | 'bitemporal' | 'versioned' | 'audited' | 'transient'
      | 'key' | 'userId' | 'id' | 'valid' | 'system' | 'from' | 'to' | 'createdOn' | 'derived' | 'objectStorage'
      | 'GET' | 'POST' | 'PUT' | 'PATCH' | 'DELETE'
      | serviceCategoryModifier
      | inOperator | stringOperator
      ) {notifyErrorListeners(_input.LT(-1), "Unrecognized AssociationEnd modifier: " + _input.LT(-1).getText(), null);};
displayModifier: displayKeyword '(' thisMemberReferencePath ')'
    | displayKeyword ('(' ')')? {notifyErrorListeners($start, "display needs its property in parentheses, for example display(this.title).", null);};
displayKeyword: 'display';
parameterizedPropertyModifier: 'createdBy' | 'lastUpdatedBy'
    | ( Identifier
      | 'package'
      | 'enumeration' | 'interface' | 'class' | 'association' | 'projection' | 'service' | 'user'
      | 'abstract' | 'extends' | 'implements'
      | 'native'
      | 'relationship' | 'table' | 'map' | 'join' | 'external'
      | 'multiplicity' | 'orderBy'
      | aggregateFunction
      | 'criteria' | 'authorize' | 'validate' | 'conflict'
      | 'systemTemporal' | 'validTemporal' | 'bitemporal' | 'versioned' | 'audited' | 'transient'
      | 'key' | 'private' | 'userId' | 'id' | 'valid' | 'system' | 'from' | 'to' | 'createdOn' | 'version' | 'derived' | 'objectStorage'
      | 'owned' | 'display' | 'final'
      | 'GET' | 'POST' | 'PUT' | 'PATCH' | 'DELETE'
      | serviceCategoryModifier
      | inOperator | stringOperator
      ) {notifyErrorListeners(_input.LT(-1), "Unrecognized ParameterizedProperty modifier: " + _input.LT(-1).getText(), null);};
parameterModifier: 'id' | 'version' | 'userId'
    | ( Identifier
      | 'package'
      | 'enumeration' | 'interface' | 'class' | 'association' | 'projection' | 'service' | 'user'
      | 'abstract' | 'extends' | 'implements'
      | 'native'
      | 'relationship' | 'table' | 'map' | 'join' | 'external'
      | 'multiplicity' | 'orderBy'
      | aggregateFunction
      | 'criteria' | 'authorize' | 'validate' | 'conflict'
      | 'systemTemporal' | 'validTemporal' | 'bitemporal' | 'versioned' | 'audited' | 'transient'
      | 'key' | 'private' | 'valid' | 'system' | 'from' | 'to' | 'createdBy' | 'createdOn' | 'lastUpdatedBy' | 'derived' | 'objectStorage'
      | 'owned' | 'display' | 'final'
      | 'GET' | 'POST' | 'PUT' | 'PATCH' | 'DELETE'
      | serviceCategoryModifier
      | inOperator | stringOperator
      ) {notifyErrorListeners(_input.LT(-1), "Unrecognized Parameter modifier: " + _input.LT(-1).getText(), null);};

// order by
orderByDeclaration: orderByKeyword ':' orderByMemberReferencePath (',' orderByMemberReferencePath)*;
orderByKeyword: 'orderBy';
orderByMemberReferencePath: thisMemberReferencePath orderByDirection?;
orderByDirection: 'ascending' | 'descending';

// criteria
criteriaExpression
    : left=criteriaExpression '&&' right=criteriaExpression  #CriteriaExpressionAnd
    | left=criteriaExpression '||' right=criteriaExpression  #CriteriaExpressionOr
    | '(' criteriaExpression ')'                             #CriteriaExpressionGroup
    | 'all'                                                  #CriteriaAll
    | source=expressionValue operator target=expressionValue #CriteriaOperator
    | expressionMemberReference 'equalsEdgePoint'            #CriteriaEdgePoint
    | 'native' '(' identifier ')'                            #CriteriaNative
    ;
expressionValue
    : literal
    | literalList
    | thisMemberReferencePath
    | typeMemberReferencePath
    | nativeLiteral
    | parameterReference
    ;
expressionMemberReference: thisMemberReferencePath | typeMemberReferencePath;
literalList: '(' literalListElement (',' literalListElement)* ')';
literalListElement: literal | typeMemberReferencePath;
nativeLiteral: 'user';
operator
    : equalityOperator
    | inequalityOperator
    | inOperator
    | stringOperator
    ;
equalityOperator: '==' | '!=';
inequalityOperator: '<' | '>' | '<=' | '>=';
inOperator: 'in';
stringOperator: 'contains' | 'startsWith' | 'endsWith';

// references
interfaceReference: identifier;
classReference: identifier;
classifierReference: identifier;
enumerationReference: identifier;
projectionReference: identifier;
dataTypePropertyReference: identifier;
associationEndReference: identifier;
referencePropertyReference: identifier;
parameterizedPropertyReference: identifier;
associationReference: identifier;
tableReference: identifier;
columnReference: identifier;
parameterReference: identifier;

thisMemberReferencePath: 'this' ('.' associationEndReference)* '.' dataTypePropertyReference;
typeMemberReferencePath: classReference ('.' associationEndReference)* '.' dataTypePropertyReference;

identifier
    : Identifier
    | keywordValidAsIdentifier
    ;

keywordValidAsIdentifier
    : 'package'
    | 'enumeration' | 'interface' | 'class' | 'association' | 'projection' | 'service' | 'user'
    | 'abstract' | 'extends' | 'implements'
    | 'native'
    | 'relationship' | 'table' | 'map' | 'join' | 'external'
    | 'multiplicity' | 'orderBy'
    | 'count' | 'exists' | 'notExists' | 'sum' | 'average' | 'min' | 'max'
    | 'criteria' | 'authorize' | 'validate' | 'conflict'
    // classifierModifier
    | 'systemTemporal' | 'validTemporal' | 'bitemporal' | 'versioned' | 'audited' | 'transient'
    // dataTypePropertyModifier
    | 'id' | 'key' | 'valid' | 'system' | 'from' | 'to' | 'version' | 'createdBy' | 'createdOn' | 'lastUpdatedBy' | 'userId' | 'derived' | 'objectStorage' | 'final' | 'private'
    // associationEndModifier
    | 'owned' | 'display'
    | 'GET' | 'POST' | 'PUT' | 'PATCH' | 'DELETE'
    | 'read' | 'write' | 'create' | 'update' | 'delete'
    | 'in' | 'contains' | 'startsWith' | 'endsWith'
    ;

literal
    :    integerLiteral
    |    floatingPointLiteral
    |    booleanLiteral
    // TODO: Character Reladomo types and character literals?
    |    characterLiteral
    |    stringLiteral
    |    nullLiteral
    ;

integerLiteral       : IntegerLiteral;
floatingPointLiteral : FloatingPointLiteral;
booleanLiteral       : BooleanLiteral;
characterLiteral     : CharacterLiteral;
stringLiteral        : StringLiteral;
nullLiteral          : LITERAL_NULL;
