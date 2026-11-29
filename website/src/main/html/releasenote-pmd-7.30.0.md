# New and noteworthy ️

## Security fixes ️

All known security vulnerabilities are described in full detail on the page PMD Security. This release, the following security vulnerabilities were fixed:

GHSA-p8c4-pmh9-36vf: Uncontrolled recursion (StackOverflowError) in regex matching of several PMD rules for crafted input.
Several rules (UnnecessaryImport, AvoidUsingHardCodedIP, VfUnescapeEl) used regular expressions that could throw a StackOverflowError on crafted, very long input (for example a Javadoc comment, string literal or attribute value of a few kilobytes), which aborted the whole analysis run. The patterns now match in linear time without deep recursion, so such input no longer causes an error.
Affected versions: net.sourceforge.pmd:pmd-core >= 7.0.0, <= 7.29.0; net.sourceforge.pmd:pmd-java >= 6.34.0, <= 7.29.0; net.sourceforge.pmd:pmd-visualforce >= 5.6.0, <= 7.29.0


# New and Changed Rules ️

## New Rules ️

The new Java rule ControlFlowInTest reports control flow in test methods that can obscure which assertions are executed. It checks conditionals, switch statements and expressions, explicit throw statements, try statements with catch clauses, and plain try-finally statements. Loops are allowed by default and can be reported by setting allowLoops to false.

## Changed Rules ️

The Apex rule ApexUnitTestShouldNotUseSeeAllDataTrue has a new property reportConnectApi. It defaults to true. Set it to false, and the rule does not report seeAllData=true on a test class or test method that calls a ConnectApi method, since most ConnectApi methods require seeAllData=true in tests. A call to a setTest... method does not stop the rule from reporting, because it only registers test data. Nor does a call to the regular method whose test data a setTest... call in the same test registers (see #7236).

## Deprecated Rules ️

The Java rule AddEmptyString is deprecated without replacement and will be removed with PMD 8.0.0. Its performance claim is not valid on modern JDKs: constant string concatenations are evaluated at compile time, and replacing concatenation with toString() or String.valueOf() does not generally improve performance. The rule is excluded when referencing the whole Performance category, but explicit rule references continue to work during the deprecation period.

# Fixed Issues ️

## apex

- #7108: [apex] Expose DML AccessMode (as user / as system) for XPath rules
- #7182: [apex] Expose the referenced type name on ClassRefExpression for XPath rules

## apex-bestpractices

- #5669: [apex] ApexUnitTestMethodShouldHaveIsTestAnnotation: Violation range should only cover the method name
- #7236: [apex] ApexUnitTestShouldNotUseSeeAllDataTrue: False positive for test classes that call ConnectApi

## apex-design

- #4863: [apex] CyclomaticComplexity: False negative with switch statements

# apex-errorprone

- #5906: [apex] MethodWithSameNameAsEnclosingClass: Violation range should only cover the method name

## core

- #5760: [core] SarifRenderer does not respect relativizeRoots

## java

- #7144: [java] Lambda block body that cannot complete normally is not treated as value-compatible
- #7240: [java] “Not a Java binary name” when importing a class with non-ASCII (e.g. Japanese) letters in its name; the whole file is skipped
- #7313: [java] Casts to boolean and boolean equality are not folded as constant expressions

## java-bestpractices

- #5016: [java] UnusedAssignment: False positive boolean flag for execution and reset in finally
- #7070: [java] CheckResultSet: False negative caused by unrelated if/while
- #7116: [java] New rule: ControlFlowInTest
- #7216: [java] GuardLogStatement: False positive on SLF4J parameterised calls whose arguments are wrapped with logstash value(…)

## java-codestyle

- #6731: [java] UnnecessaryFullyQualifiedName: False positive for lombok.Builder annotation
- #7215: [java] UnnecessaryImport: False positive for on-demand imports with incomplete aux-classpath
- #7396: [java] UnnecessaryImport: Fix StackOverflowError for very long Javadoc references

## java-design

- #5798: [java] NPathComplexity: Short-circuit operators outside of conditions counted as branches
- #7277: [java] AvoidRethrowingException: False negative if rethrow is wrapped in a block, ExceptionAsFlowControl false positive instead
- #7279: [java] InternalApiUsage: False positive when static field is used in constructor

## java-errorprone

- #4531: [java] MissingStaticMethodInNonInstantiatableClass: False positive with multiple top-level classes
- #7275: [java] AvoidBranchingStatementAsLastInLoop: False negative when the statement is in a bare block

## java-multithreading

- #2786: [java] UseConcurrentHashMap: False positive for ConcurrentSkipListMap

## java-performance

- #6327: [java] AddEmptyString: Deprecate rule because performance claim is not valid anymore
- #7327: [java] AvoidArrayLoops: False negative for a copy loop whose body has no braces

## jsp

- #5092: [jsp] Parse error when <!DOCTYPE> or <?xml?> follows other content

## kotlin

- #7168: [kotlin] Add @TypeName to VariableDeclaration, fix destructuring type leak
- #7171: [kotlin] Support the ..< range operator (Kotlin 1.9)

## misc

- #6655: Deprecate ANTLR generated lexer implementation classes

# Merged pull requests ️

- #7168: [kotlin] Add @TypeName to VariableDeclaration, fix destructuring type leak - Peter Paul Bakker (@stokpop)
- #7172: Fix #6655: Deprecate antlr4 generated lexers - Sören Glimm (@UncleOwen)
- #7175: [core] Fix #5760: Honor relative paths in SARIF reports - subotac (@subotac)
- #7176: [apex] Fix #4863: Count switch cases in cyclomatic complexity - subotac (@subotac)
- #7179: [kotlin] Fix #7171: Support the ..< range operator (Kotlin 1.9) - Andrew Hannah (@ahannah9)
- #7181: [core] chore: Report unprocessed files in DeterministicOutputListenerWrapper - Shivam Maurya (@shivampwm2020)
- #7192: [java] Fix #7070: CheckResultSet under unrelated if and while conditions - João Gabriel Alves Junior (@Gabrieljr42)
- #7195: [doc] Remove unnecessary scrollbars - Zbynek Konecny (@zbynek)
- #7196: [apex] Fix #7108: Expose DML AccessMode as XPath attribute - João Gabriel Alves Junior (@Gabrieljr42)
- #7198: [java] Fix #6731: Support lombok.Builder (fix UnnecessaryFullyQualifiedName false positive) - markxu (@markjoin123)
- #7201: [apex] Fix #7182: Expose the referenced type name on ClassRefExpression - Lyin-OTTF (@Lyin-OTTF)
- #7202: [java] Fix #4531: MissingStaticMethodInNonInstantiatableClass false positive with multiple top-level classes - markxu (@markjoin123)
- #7217: [java] Fix #7215: Handle qualified types from unresolved on-demand imports - Eymen Onar (@Eymenonar)
- #7218: [java] Fix #7144: Fix lambda block body compatibility - Noor Ahmadi (@noor-ahmadi)
- #7225: [java] Fix #7216: GuardLogStatement: accept logstash structured arguments - Prince Jain (@princejain756)
- #7235: [java] Fix #5016: UnusedAssignment: field may be read by a method call - Vincent Potuček (@Pankraz76)
- #7237: [apex] Fix #7236: ApexUnitTestShouldNotUseSeeAllDataTrue: Add reportConnectApi property - David Schach (@dschach)
- #7243: [java] Lombok: don’t double the is prefix of boolean getters - Vincent Potuček (@Pankraz76)
- #7244: [core] Fix #7240: Accept non-ASCII letters in Java binary and package names - JohnnyXu (@xubenqiang)
- #7246: [java] Fix #7116: Add ControlFlowInTest rule - Michal Kollarčik (@MichalKollarcik)
- #7252: [jsp] Fix #5092: Allow XML declaration and doctype after other content - Daksh Tyagi (@InnoxCodes)
- #7253: [java] Fix #5798: NPath should not count && and || in plain value expressions - Daksh Tyagi (@InnoxCodes)
- #7255: [dist] Ship ControlsFX 8 and 11 for the designer - Andreas Dangel (@adangel)
- #7256: [doc] Fix deleted assertion rule names in PMD 7 release notes - Greg Oledzki (@greg-at-moderne)
- #7257: [cli] Refactor progress bar logic - Andreas Dangel (@adangel)
- #7258: [doc] Remove pmd-commits mailing list from doc - Andreas Dangel (@adangel)
- #7263: [apex] Fix #5669: Report ApexUnitTestMethodShouldHaveIsTestAnnotation only on the method name - HawkForge (@HawkForge)
- #7264: [apex] Fix #5906: MethodWithSameNameAsEnclosingClass range is too broad - HawkForge (@HawkForge)
- #7280: [java] Fix #7279: InternalApiUsage false positive in records and enums - dodoshell (@dodoshell)
- #7283: [java] Fix #7275: Handle bare blocks in AvoidBranchingStatementAsLastInLoop - kayokoi Zhang (@wozhenbang2004)
- #7286: [doc] Add commercial support section - Andreas Dangel (@adangel)
- #7287: [java] Fix #7277: Recognize rethrows through bare blocks - João Gabriel Alves Junior (@Gabrieljr42)
- #7301: [java] Prepare deprecation of asCtx in pmd-java (part of #4814) - Sören Glimm (@UncleOwen)
- #7303: [core] Remove FileUtil.java - Sören Glimm (@UncleOwen)
- #7311: [java] Fix #6237: Deprecate AddEmptyString without replacement - Amrit Kang (@amritkang165)
- #7314: [java] Fix #7313: Fold casts to boolean and boolean equality - sary (@saryn17)
- #7334: [doc] Fix dead links in the docs and README - Mark Santos (@markksantos)
- #7344: [cli] Fix hanging PmdCliTest under Windows with git bash - Andreas Dangel (@adangel)
- #7351: [xml] refactor: move internal AST classes into package lang.xml.ast - Andreas Dangel (@adangel)
- #7368: chore: Store mvnw.cmd with CRLF as-is - Andreas Dangel (@adangel)
- #7369: [doc] Improve issue templates using forms - Andreas Dangel (@adangel)
- #7370: [ci] Add PR automation workflows - Andreas Dangel (@adangel)
- #7371: [ci] Add workflow to clean up stale pull request reports - Andreas Dangel (@adangel)
- #7375: [java] Fix #2786: Exempt ConcurrentMap implementations from UseConcurrentHashMap - kayokoi Zhang (@wozhenbang2004)
- #7396: [java] UnnecessaryImport: Fix StackOverflowError for very long Javadoc references - Andreas Dangel (@adangel)
