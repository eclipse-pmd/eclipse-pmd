# New and Changed Rules ️

## New Rules ️

- The new Java rule `AssertWithoutMessage` reports assert statements that do not provide a detail message.
- The new Java rule `MarkdownJavadocBeforeJava23` reports comments starting with ///, so they can be reviewed before switching to Java 23. The rule stays off for Java 23 and later.
- The new Java rule `TooManyLifecycleMethods` reports classes that use the same test framework lifecycle annotation (such as @BeforeAll or @BeforeEach) on multiple methods. That might make the test setup hard to understand.
- The new Java rule `ReplaceSystemPropertyCalls` reports calls to System.getProperty() that can be replaced by using another method, such as System.lineSeparator() instead of System.getProperty("line.separator"). Using dedicated methods like that is less prone to typos and improves performance.
- The new Java rule `UseInstanceofPattern` reports casts that can be replaced by a pattern variable from a JEP 394 instanceof check.
- The new Java rule `UnnecessaryStringConcatenation` reports empty string literals that can be removed from a concatenation without changing its value, e.g. "" + s + " suffix" instead of s + " suffix". It also reports s += "" if s is a local variable known to hold a non-null string. Empty strings needed to convert a value to a string, e.g. "" + 1, are not reported.

## Changed Rules ️

- The Apex rule `ApexSOQLInjection` now reports violations on the whole Database.query / Database.countQuery call instead of on the unsafe variable. The rule message now names the unsafe variable, e.g. “Avoid untrusted/unescaped variables in DML query: userToContactLookupField”. Because both the location and the message change, existing // NOPMD comments may need to move to the first line of the call. Baselines or tools that match violations by message or line will show these as new violations.
- The Java rule `AvoidBranchingStatementAsLastInLoop` now also reports throw statements in loops. The rule now provides a new property checkThrowLoopTypes that determines in which loops should the throw statements be reported.
- The property ignoredAnnotations of the rule `UnnecessaryConstructor` is now deprecated and no longer has any effect. The rule now ignores constructors annotated with any annotation other than @SuppressWarnings.
- The Java rule `CloseResource` has a new optional property, requiredResourceMethodPatterns, to require closing resources returned by selected methods even when their types or factory methods are otherwise allowed. This can distinguish resource-backed streams from ordinary streams without removing the general stream exemption. By default, the property contains the methods from java.nio.file.Files that return streams that must be closed.
- The Java rule `CommentRequired` is now easier to configure, and its defaults have changed:
    - By default, only public and protected elements are reported. The new property minimumVisibility changes this threshold.
    - The rule now uses the effective visibility of elements: a public method in a private class is treated as private.
    - Records and annotation types are now checked as well. The new property typeCommentRequirement covers all types: classes, interfaces, enums, records and annotation types.
    - The new property methodCommentRequirement covers methods and constructors of any visibility.
    - The new property value whenVisible requires comments only for elements with at least the minimumVisibility. The value required applies at any visibility.
    - The properties classCommentRequirement, enumCommentRequirement, publicMethodCommentRequirement, protectedMethodCommentRequirement and packageMethodCommentRequirement are deprecated. They still work for the elements they name, but the new defaults and the use of effective visibility also apply to existing configurations. They can’t be combined with minimumVisibility or their replacement property, or be set to whenVisible.
    - To still require comments for types and fields of any visibility, set typeCommentRequirement and fieldCommentRequirement to required. If you still use classCommentRequirement or enumCommentRequirement, set both of these to required instead of typeCommentRequirement.
- The Java rule `ReplaceJavaUtilDate` has a new property reportSqlTypes. By default, the rule still reports java.sql.Date, java.sql.Time, java.sql.Timestamp and their subtypes. Set the property to false to allow these types, e.g. in JDBC code.

# Fixed Issues ️


## core

- #4632: [core] CPD SARIF support
- #6236: [core] Log “No files to analyze.” message on INFO instead of warning
- #6869: [core] AssertionError in DeterministicOutputListenerWrapper.close() under high file/violation count with multithreading
- #7306: [core] IntelliJ and DeterministicOutputListenerWrapperTest
- #7482: [core] XPath: declare the standard prefix map
- #7484: [core] Report Format XSLT with pmd-nicerhtml.xsl uses deprecated name attribute for links
- #7570: [core] CPD ignores –relativize-paths-with

## cli

- #7468: [cli] Random “An unknown exception occurred” errors when the progress bar writes to a non-interactive output (StringIndexOutOfBoundsException in ProgressBarUtil)

## doc

- #7470: [doc] Use html-proofer for the website

## apex-bestpractices

- #7332: [apex] QueueableWithoutFinalizer: False negative when Queueable/QueueableContext is qualified with System namespace

## apex-design

- #6261: [apex] AvoidBooleanMethodParameters: False positive on getter and setter

## apex-security

- #4019: [apex] ApexCRUDViolation: False negative inside of DML inside property getter/setter
- #5463: [apex] ApexCRUDViolation: False negative for SOQL inside property getter/setter
- #5511: [apex] ApexSharingViolations violation for classes without modifiers includes all lines as location of the violation
- #5633: [apex] ApexCRUDViolation: False positive due to SObject name case sensitive check
- #5734: [apex] ApexSOQLInjection: Violation range should cover the whole method call
- #6624: [apex] ApexCRUDViolation: False negative for DML on list-indexed element

## go

- #6235: [go] Go tokenizer doesn’t recognize tilde syntax for specifying underlying types

## java

- #4436: [java] \[7.0-rc1] Processing errors: Disambiguation pass should resolve everything except qualified ctor calls
- #5794: [java] Error parsing Java class with 7.14.0 (Disambiguation pass…)
- #7147: [java] Protected access check ignores enclosing classes, the qualifier type and the constructor form
- #7152: [java] Type-name-qualified invocation filters out instance methods before overload resolution
- #7266: [java] Class file streams opened by AsmSymbolResolver are never closed, and ResolutionFailure.UNKNOWN keeps the whole type system reachable
- #7392: [java] PMD 7.29.0 fails to resolve a switch pattern variable passed to an anonymous class constructor
- #7394: [java] ParseException for a record declared in an annotation interface
- #7475: [java] Processing error “Disambiguation pass should resolve everything except qualified ctor calls” for a class with a static on-demand import of itself and an implements clause
- #7565: [java] Error for record with Lombok Builder and annotated component

## java-bestpractices

- #2132: [java] New rule for simplifiable system property access: ReplaceSystemPropertyCalls
- #2616: [java] New rule: TooManyLifecycleMethods in unit tests
- #2949: [java] New rule: AssertWithoutMessage
- #4781: [java] JUnitTestsShouldIncludeAssert: False positive with BDDMockito’s then()
- #5665: [java] Example of GuardLogStatement is not applicable to Slf4j
- #5761: [java] New rule: UseInstanceofPattern
- #7269: [java] UnusedAssignment: False negative when a lambda parameter is overwritten before it is read
- #7308: [java] MethodReturnsInternalArray: document that private methods are not checked
- #7310: [java] UnusedAssignment: False positive for i++ in a do-while condition
- #7338: [java] UnusedAssignment: False positive on conditionally overwritten field when method exits via return
- #7341: [java] ArrayIsStoredDirectly: False negative when arrays stored through a generic accessor
- #7425: [java] UnusedAssignment: False negative when a variable is reassigned in every branch of a total switch

## java-codestyle

- #3791: [java] UnnecessaryConstructor: False positive with annotated ctor
- #7331: [java] New Rule: Unnecessary string concatenation
- #7595: [java] LambdaCanBeMethodReference: False positive when the receiver contains a method call

## java-design

- #4022: [java] ImmutableField: False negative when only assigned in non-static initializer
- #4547: [java] ImmutableField: False negative on static field
- #5610: [java] FinalFieldCouldBeStatic: False positive on some fields annotated with Mockito Spy
- #7328: [java] CollapsibleIfStatements: False negative when a bare block separates the two if statements

## java-documentation

- #4515: [java] CommentRequired: False negative for annotations and records
- #4570: [java] CommentRequired: Private classes and members should not be flagged by default
- #7057: [java] New rule: MarkdownJavadocBeforeJava23

## java-errorprone

- #2261: [java] AvoidBranchingStatements: False negative for throw in loops
- #4469: [java] DoNotTerminateVM: False negative when system exit in lambda
- #6562: [java] CloseResource: Disallow allowedResourceTypes classes returned by certain methods
- #6629: [java] ImplicitSwitchFallThrough: Improve documentation of fallthrough comment behavior
- #7270: [java] CloseResource: False negative when a resource declared inside a lambda body
- #7278: [java] FinalizeOnlyCallsSuperFinalize: False negative when super.finalize() is inside a bare block
- #7309: [java] TestClassWithoutTestCases: document that abstract classes and interfaces are not checked
- #7554: [java] ReplaceJavaUtilDate: Make JDBC date type reports configurable

## java-performance

- #3775: [java] ConsecutiveAppendsShouldReuse: False negative when .append is wrapped by brace
- #7271: [java] UseStringBufferForStringAppends: False negative when append inside a forEach lambda
- #7276: [java] UseArraysAsList: False negative when List.add call is inside a bare block or without a block

## java-security

- #7329: [java] InsecureCryptoIv / HardCodedCryptoKey: False negative with qualified field access (e.g. this.field)

## kotlin

- #7345: [kotlin] Add @TypeName to MultiVariableDeclaration
- #7538: [kotlin] Update kotlin-type-mapper to 0.9.0

## test

- #7483: [test] RuleTst does not fail when a rule cannot be initialized

# Merged pull requests ️

- #7083: [go] Fix #6235: Go tokenizer doesn’t recognize tilde syntax for specifying underlying types - Ethan Stoner (@ethanstoner)
- #7200: [java] Fix #4515, #4570: CommentRequired - new properties minimumVisibility and methodCommentRequirement - Zbynek Konecny (@zbynek)
- #7226: [apex] Fix #6261: Exclude property accessors from AvoidBooleanMethodParameters - Nihal Gupta (@behalnihal)
- #7241: [java] Lombok: support @<!-- -->Builder on types - Vincent Potuček (@Pankraz76)
- #7268: [apex] Fix #5734: Report SOQL injection violations at query calls - João Gabriel Alves Junior (@Gabrieljr42)
- #7272: [java] Fix #7269: Track initial lambda parameter assignments - João Gabriel Alves Junior (@Gabrieljr42)
- #7273: [java] Fix #7270: CloseResource checks inside lambdas - João Gabriel Alves Junior (@Gabrieljr42)
- #7282: [java] Fix #7266: Close class file streams and stop retaining the type system - t-gergely (@t-gergely)
- #7284: [java] Fix #7276: UseArraysAsList through bare blocks - kayokoi Zhang (@wozhenbang2004)
- #7285: [java] Fix #7278: Handle bare blocks in finalizer rules - kayokoi Zhang (@wozhenbang2004)
- #7296: [core] Fix #6869: Don’t hide analysis Error behind AssertionError - Andreas Dangel (@adangel)
- #7298: [core] Rename Renderer.flush() to Renderer.close() - Sören Glimm (@UncleOwen)
- #7299: [java] Fix #7152: Consider instance methods for type-name-qualified calls - sary (@saryn17)
- #7305: [java] Remove InefficientStringBufferingRule.isInStringBufferOperationChain() - Sören Glimm (@UncleOwen)
- #7307: [java] Fix #7271: UseStringBufferForStringAppends: report appends inside forEach lambdas - Mohd Azmaan (@MohdAzmaan1)
- #7312: [java] Fix #7310: UnusedAssignment false positive for increment in do-while condition - dodoshell (@dodoshell)
- #7315: [java] Fix #7147: Check protected access as in JLS 6.6.2 - sary (@saryn17)
- #7330: [java] Fix #7329: Resolve this-qualified fields in InsecureCryptoIv and HardCodedCryptoKey - dodoshell (@dodoshell)
- #7332: [apex] QueueableWithoutFinalizer: False negative when Queueable/QueueableContext is qualified with System namespace - ahmedmonsef184 (@ahmedmonsef184)
- #7333: [apex] Fix #6624: ApexCRUDViolation: report DML on a list element accessed by index - ahmedmonsef184 (@ahmedmonsef184)
- #7335: [java] Fix #7308: Document private method behavior in MethodReturnsInternalArray - sahithib20 (@sahithib20)
- #7336: [java] Fix #7328: CollapsibleIfStatements: report nested if behind bare blocks - Aditya Nikam (@adityaanikam)
- #7337: [core] Untangle HTML renderers and fix two bugs on the way - Sören Glimm (@UncleOwen)
- #7343: [java] Prefix comments about incomplete auxclasspath workarounds - Andreas Dangel (@adangel)
- #7345: [kotlin] Add @TypeName to MultiVariableDeclaration - Peter Paul Bakker (@stokpop)
- #7346: [core] Fix #7306: Don’t close System.out in DeterministicOutputListenerWrapperTest - Sören Glimm (@UncleOwen)
- #7349: [test] build: replace pmd-core test-jar with new module pmd-lang-dummy - Andreas Dangel (@adangel)
- #7353: [java] Follow-Up on #7048: Add tests to AvoidDuplicateLiterals.xml, PrimitiveWrapperInstantiation.xml and SuspiciousOctalEscape.xml - Sören Glimm (@UncleOwen)
- #7354: [java] Fix #7331: New rule UnnecessaryStringConcatenation - Ashfaq Riyaldeen (@Ashfaq-Riyaldeen)
- #7365: [java] Fix #7057: New rule: MarkdownJavadocBeforeJava23 - Noor Ahmadi (@noor-ahmadi)
- #7374: [java] Fix #3775: Detect consecutive appends across single-statement blocks - kayokoi Zhang (@wozhenbang2004)
- #7377: [java] Fix #7341: ArrayIsStoredDirectly follows local variables and generic calls and consistently excludes static fields - jantrw (@jantrw)
- #7378: [java] Fix #7309: Update documentation, fix TestFrameworksUtil.isJUnit5NestedClass - Sören Glimm (@UncleOwen)
- #7379: [java] Fix #7338: UnusedAssignment false positive on field store before return in or after finally - dev_Hakaze (@arimu1)
- #7391: [apex] Fix #5633: ApexCRUDViolation: Ignore case of object names in CRUD checks - Disha (@disha94-sf)
- #7395: [java] Fix #7394: Support record declarations in annotation interfaces - Mark Michaelis (@mmichaelis-cm)
- #7397: [java] Fix #7392: Resolve switch patterns before constructor inference - 爱星 (@CEXpp)
- #7400: [test] build: replace kotlin-test-junit with kotlin-test-junit5 - Andreas Dangel (@adangel)
- #7401: [java] Fix #4436, #5794: “Disambiguation pass should resolve everything except qualified ctor calls” - Clément Fournier (@oowekyala)
- #7402: [apex] Fix #4019, #5463: ApexCRUDViolation false negative in property accessors - Vincent Potuček (@Pankraz76)
- #7403: [java] Fix #5761: New rule: UseInstanceofPattern - Sören Glimm (@UncleOwen)
- #7406: [java] Fix #4469: DoNotTerminateVM: handle lambdas, anonymous classes, and method references consistently - José Toledo (@jtoledo3970)
- #7415: [java] Fix #2949: New rule: AssertWithoutMessage - Zbynek Konecny (@zbynek)
- #7417: [apex] Fix #5511: Report only the class name for ApexSharingViolations - Disha (@disha94-sf)
- #7418: [java] Fix #3791: Preserve annotated constructors - Belal Embaby (@Bembaby)
- #7419: [java] Fix #2261: AvoidBranchingStatementAsLastInLoopRule: false negative for throw in loops - Zbynek Konecny (@zbynek)
- #7426: [java] Fix #7425: UnusedAssignment false negative when all switch branches reassign - markxu (@markjoin123)
- #7427: [java] UnsynchronizedStaticFormatter: Add testcase for #4688 - Zbynek Konecny (@zbynek)
- #7431: [java] Fix #2616: New rule: TooManyLifecycleMethods in unit tests - Zbynek Konecny (@zbynek)
- #7439: [java] Fix #4781: UnitTestShouldIncludeAssert: Treat BDDMockito then().should() as assertion - Asım Mirza Çiftler (@Asimmirzac)
- #7440: [java] Fix #2132: New rule ReplaceSystemPropertyCalls - Zbynek Konecny (@zbynek)
- #7442: [apex] Prepare deprecation of asCtx in pmd-apex (part of #4814) - Sören Glimm (@UncleOwen)
- #7443: Configure wget to retry - Sören Glimm (@UncleOwen)
- #7450: [core] Fix #4632: Add SARIF renderer for CPD - Matthias Bünger (@Bukama)
- #7451: [java] Fix #6629: ImplicitSwitchFallThrough: Clarify fall-through comment placement for braced switch cases - Amrit Kang (@amritkang165)
- #7452: [java] Fix #6562: Add required resource method patterns to CloseResource - Amrit Kang (@amritkang165)
- #7453: [docs] repair merge fail in release notes - Sören Glimm (@UncleOwen)
- #7460: [java] remove minimumLanguageVersion from ReplaceSystemPropertyCalls - Sören Glimm (@UncleOwen)
- #7469: [cli] Fix #7468: Serialize non-interactive progress-bar updates - markxu (@markjoin123)
- #7471: [chore] Update typos.toml - Sören Glimm (@UncleOwen)
- #7472: [doc] Fix #7470, #7484: Use html-proofer to check links - Zbynek Konecny (@zbynek)
- #7473: [ci] PR automation: Adjust PR title and milestone fixed issues - Andreas Dangel (@adangel)
- #7474: [doc] Update release notes and quickstart ruleset - Andreas Dangel (@adangel)
- #7478: [java] Follow-up to #7452: Add defaults for requiredResourceMethodPatterns property of CloseResourceRule - Sören Glimm (@UncleOwen)
- #7479: [java] Fix #5610: FinalFieldCouldBeStatic: Ignore fields annotated with Mockito’s @<!-- -->Spy - Staff engineer (@alphaNumericEntity)
- #7480: [core] refactor: move rulesets and categories to META-INF/pmd/ - Andreas Dangel (@adangel)
- #7495: [java] Fix #4022: ImmutableField: Consider assignments in instance initializers - Pranav N (@PranavNagaraji)
- #7499: [java] Fix #5665: GuardLogStatement: Show the SLF4J fluent API in the example - Pranav N (@PranavNagaraji)
- #7506: [core] Fix #6236: Log empty PMD analyses at INFO - Dmytro Shubchynskyi (@Shubchynskyi)
- #7508: [test] Fix #7483: RuleTst fails when a rule cannot be initialized - Peter Paul Bakker (@stokpop)
- #7509: [core] Fix #7482: XPath: declare the standard prefix map - Peter Paul Bakker (@stokpop)
- #7511: [java] Fix #4547: ImmutableField: Report static fields that are never written - Pranav N (@PranavNagaraji)
- #7530: [ci] Cache Maven wrapper - Andreas Dangel (@adangel)
- #7533: [doc] Do not update gems as part of documentation build - Zbynek Konecny (@zbynek)
- #7538: [kotlin] Update kotlin-type-mapper to 0.9.0 - Peter Paul Bakker (@stokpop)
- #7542: chore: fix chained .append() continuation indentation in pmd-core - Hrushikesh Ramilla (@Hrushikesh-ramilla)
- #7554: [java] ReplaceJavaUtilDate: Make JDBC date type reports configurable - litoxe (@litoxe)
- #7566: [java] Fix #7565: Error for record with Lombok Builder and annotated component - Raj Chhetri (@therajchhetri)
- #7571: [core] Fix #7570: CPD: Respect –relativize-paths-with - Andreas Dangel (@adangel)
- #7581: [java] Use the correct Java platform classes for older Java versions (ct.sym) - Andreas Dangel (@adangel)
- #7596: [java] Fix #7595: LambdaCanBeMethodReference: False positive when the receiver contains a method call - Raphael Vullriede (@rvullriede)
- #7601: [core] CPD MarkdownRenderer: Properly escape file names - Andreas Dangel (@adangel)
