# New and noteworthy ️

## Security fixes ️

All known security vulnerabilities are described in full detail on the page PMD Security. This release, the following security vulnerabilities were fixed:

- GHSA-wj6q-xw9m-26p6: Arbitrary file disclosure in CPD via symlinks in analyzed sources.
  When collecting files, CPD followed symbolic links, even if their targets were outside the scanned directory. This allowed reading any file accessible to the user running CPD. If a CI/CD pipeline runs CPD on untrusted source code (e.g. a pull request from an external contributor), an attacker could commit two symlinks pointing to the same file outside the project. CPD detected them as duplicates and wrote the full content of the target file into the report. If the report was published, e.g. as a CI artifact, the attacker could read it.
  With this fix, neither PMD nor CPD follows symbolic links anymore when collecting files to analyze.
  Affected versions: PMD >= 6.54.0 and <= 7.28.0. If you run CPD on untrusted source code, it is recommended to upgrade PMD.
  Reported by Dan (@7alen7). Independently reported by lapeace (@ThejasRajamoney).

- GHSA-5x5v-644m-q2qc: XSS via externalInfoUrl in HTML report formats.
  The html and summaryhtml renderers inserted a rule’s externalInfoUrl into generated reports without escaping or URL-scheme validation. With a crafted ruleset, this allowed injected markup that runs when the report is opened (with --show-suppressed), or javascript: links that run when clicked. This only affects setups where PMD loads an untrusted ruleset and the resulting HTML report is viewed in a browser.
  Affected versions: PMD 7.28.0 and earlier. If you use the html or summaryhtml report formats, it is recommended to upgrade PMD.
  Reported by lapeace (@ThejasRajamoney).
  
- GHSA-x2h8-xxj6-pf6c: XSS via rule name in summaryhtml report format.
  The summaryhtml renderer wrote rule names into the report without HTML escaping. A ruleset with a crafted rule name could inject JavaScript that runs in the browser of anyone who opens the report. This affects setups that use --format summaryhtml together with a ruleset from an untrusted source, e.g. CI/CD pipelines that use a ruleset from a pull request by an external contributor. If the report is served from a web host (e.g. a CI dashboard), the script runs in that origin. This is a follow-up to CVE-2026-28338, whose fix did not cover the summaryhtml renderer.
  Affected versions: PMD 7.28.0 and earlier. If you use the summaryhtml report format, it is recommended to upgrade PMD.
  Reported by Dan (@7alen7). Independently reported by lapeace (@ThejasRajamoney).
  
- GHSA-9hm5-r2r7-hjcq: Local file reads through XXE in PMD rule tests.
  Normal usage of PMD for analyzing source code is not affected. Only projects that develop custom rules and test them with PMD’s rule test framework (modules pmd-test and pmd-test-schema) are affected.
  The parser for rule-test XML files did not disable DTDs and external entities. A crafted rule-test XML file could therefore read a local file and place its contents into a parsed test description. Since the description is used as the name of the JUnit test, the file contents could appear in test results. This is relevant when rule-test XML files from untrusted sources are executed, e.g. in a CI/CD pipeline for pull requests from external contributors.
  With this fix, DTDs are disabled. Rule-test XML files containing a DOCTYPE declaration are rejected. This was never officially supported, as PMD doesn’t provide a DTD for rule-test XML files.
  Affected versions: pmd:pmd >= 3.9, net.sourceforge.pmd:pmd-test <= 6.47.0, net.sourceforge.pmd:pmd-test-schema <= 7.28.0. If you test custom rules with PMD’s rule test framework, it is recommended to upgrade PMD.
  Reported by lapeace (@ThejasRajamoney).
  
- GHSA-wv72-2ccf-28gj: Blind SSRF through Visualforce metadata parser.
  When resolving custom field types, the Visualforce module parsed Salesforce *.field-meta.xml files from the analyzed source tree without disabling external DTD loading. A crafted metadata file could therefore make PMD send a request to an attacker-chosen URL during analysis. This affects users who analyze Visualforce code from untrusted sources, such as pull requests.
  Affected versions: net.sourceforge.pmd:pmd-visualforce >= 6.30.0, <= 7.28.0
  Reported by lapeace (@ThejasRajamoney).
  
- GHSA-jm8j-h474-h54h: Formula injection in CSV report format via unescaped quotes in file names.
  The CSV renderer neither escaped embedded double quotes nor neutralized values starting with formula trigger characters (=, +, -, @). This let a crafted source filename, or a rule name, ruleset name or rule message from an attacker-controlled ruleset, inject a formula into the CSV report, which a spreadsheet application could evaluate when the report is opened.
  Affected versions: pmd:pmd >= 1.2, net.sourceforge.pmd:pmd-core <= 7.28.0
  Reported by lapeace (@ThejasRajamoney). Independently reported by Hama1cco (@Hama1cco).

# New and Changed Rules ️

## New Rules ️

The new Java rule ReplaceJavaUtilVector reports usages of java.util.Vector, including subclasses such as Stack, and suggests modern alternatives when thread safety is not required. It recommends ArrayList for Vector and Deque with an implementation such as ArrayDeque for Stack. A declaration such as Vector<String> v = new Vector<>() is reported only once, not twice. It replaces the rules ReplaceVectorWithList and UseArrayListInsteadOfVector, which are now deprecated (see below).

The new Java rule LocalVariableDeclarationShouldBeAtStartOfBlock enforces a code style where all local variables are declared together at the start of their block, without initialization. Optionally, the declarations can be required to be sorted by name or by type and name (see properties sortBy and caseSensitiveSorting).

The new Kotlin rule LooseCoupling reports declarations (properties, parameters, function return types) using concrete collection/map implementation types (e.g. ArrayList, HashMap) instead of the corresponding interface (e.g. List, Map). It is powered by the pmd-kotlin:typeIs() XPath function introduced in PMD 7.28.0.

## Changed Rules ️

Several Java rules now benefit from improved constant folding (see #7060), which now recognizes final local variables and unqualified instance fields initialized with constant expressions. This may change the reported violations of the following rules: AvoidReassigningLoopVariables, LiteralsFirstInComparisons, UnusedAssignment, FinalFieldCouldBeStatic, UnconditionalIfStatement, UnusedNullCheckInEquals. Notably, LiteralsFirstInComparisons may report new violations when such a constant is the argument of a comparison.

The Java rule UseExplicitTypes has a new property allowLongTypeNames. It allows using var when the explicit type name would be longer than a given minimum length configured with this property.

## Deprecated Rules ️

The Java rules ReplaceVectorWithList and UseArrayListInsteadOfVector are deprecated aliases of ReplaceJavaUtilVector. Update rule references to use the new name.

# Fixed Issues ️


## apex-performance

- #5082: [apex] EagerlyLoadedDescribeSObjectResult: False positive with fully qualified SObjectDescribeOptions/FieldDescribeOptions

## core

- #6912: [core] Include XML validation details in ruleset loading errors
- #7072: [core] Reuse compiled violationSuppressXPath queries
- #7156: [core] Analysis cache fails with ZipException on invalid archive on the auxclasspath

## groovy

- #7110: [groovy] CPD fails on GStrings that end in an interpolated variable

## html

- #5313: [html] CPD does not include the last line in the duplication chunk
- #7166: [html] endcolumn of nodes is off-by-one

## java

- #7048: [java] Deprecate getImage()/@Image and remove usages
- #7054: [java] IllegalArgumentException with wildcard in the upper bound of a type variable, in a lambda or method reference
- #7060: [java] getConstValue() returns null for constant expressions referencing final local variables
- #7133: [java] CPD: Constructor detection state leaks between files with –ignore-identifiers
- #7145: [java] Lambda with a parenthesized expression body is treated as void-compatible
- #7146: [java] Overload resolution prefers int over Integer where javac reports an ambiguity
- #7148: [java] Strict phase rejects lambda and method reference results that need boxing
- #7149: [java] Loose invocation conversion accepts int to Long and null to int
- #7150: [java] Numeric conditional with a char operand and an int constant is typed as int
- #7151: [java] Unqualified method call resolves to an enclosing class method that the inner class hides

## java-bestpractices

- #5159: [java] UnusedAssignment: False positive when using assert
- #6546: [java] New Rule: ReplaceJavaUtilVector to consolidate ReplaceVectorWithList / UseArrayListInsteadOfVector
- #6984: [java] ExhaustiveSwitchHasDefault: Improve violation messages to list missing cases
- #7018: [java] UnusedAssignment: False positive for an assignment in a condition operand that may be skipped
- #7063: [java] CheckResultSet: False positive for rs.next() ? x : y
- #7119: [java] SimplifiableTestAssertion: False negatives for assertInstanceOf, assertNull, assertNonNull
- #7213: [java] UnusedPrivateMethod / UnusedPrivateField: False positives for fully qualified @MethodSource / @FieldSource references

## java-codestyle

- #4576: [java] UseShortArrayInitializer: False positive with arrays of parametrized types (generic array creation)
- #6409: [java] UnnecessaryCast: False positive for anonymous class in Stream.map() with toList()
- #6882: [java] New Rule: Enforce local variable declarations to be at the start of a block
- #6903: [java] Enhance UseExplicitTypes to allow verbose long explicit types

## java-design

- #4815: [java] ExceptionAsFlowControl: False positive on Lambda/asynchronous
- #7117: [java] ExceptionAsFlowControl: False negative when the lambda is invoked by the method it is passed to

## java-errorprone

- #5158: [java] SingletonClassReturningNewInstance: False positive due to type cast
- #7137: [java] InvalidLogMessageFormat: False positive for unresolved exception type (incomplete auxclasspath)

## java-multithreading

- #7120: [java] NonThreadSafeSingleton: throws NoSuchElementException on a record that null checks its own fields

## java-security

- #7014: [java] InsecureCryptoIv/HardCodedCryptoKey: False negative when a hard-coded array is constructed through array element assignments
- #7015: [java] InsecureCryptoIv/HardCodedCryptoKey: False negative for unchanged default-initialized arrays

## kotlin-bestpractices

- #7092: [kotlin] New Rule: LooseCoupling

## matlab

- #2258: [matlab] CPD: Parse error with backslashes in character vectors/string literals

## plsql

- #6609: [plsql] Parse exception when comparing a parenthesized arithmetic expression in a WHERE clause
- #7223: [plsql] Deprecate AST node ASTKEYWORD_UNRESERVED

# Merged pull requests ️

- #6923: [java] Fix #6882: New Rule: Enforce that local variables are declared at the start of their scope without initialization - Will-6543 (@Will-6543)
- #6996: [java] Fix #6984: ExhaustiveSwitchHasDefault: list missing cases in the violation - Abdullah (@AzazelSensei)
- #7048: [java] Deprecate getImage()/@Image and remove usages - Sören Glimm (@UncleOwen)
- #7050: [html] Fix #5313: CPD end line without trailing newline - Eymen Onar (@Eymenonar)
- #7055: [java] Fix #7054: Capture wildcard components of intersection bounds - benstpierre (@benstpierre)
- #7059: [java] Fix #7014/#7015: InsecureCryptoIv/HardCodedCryptoKey: Detect default-initialized arrays - YukiAoto (@aoto-tech)
- #7062: [java] Fix #7060: Fix constant classification of final variable references - YukiAoto (@aoto-tech)
- #7066: [java] Fix #7063: CheckResultSet false positive with next() as ternary condition - Tanbir Hossain Ramim (@TanbirRamim)
- #7067: [java] Fix #7018: UnusedAssignment false positive for assignment in condition operand - fudian (@fudianchn)
- #7073: [core] Fix #7072: Reuse compiled violationSuppressXPath queries - YukiAoto (@aoto-tech)
- #7087: [scala] chore: Add test for #2153 - Lukas Gräf (@lukasgraef)
- #7088: [java] Fix #6903: Rewrite UseExplicitTypes as Java rule to support allowLongTypeNames - Andreas Dangel (@adangel)
- #7094: [kotlin] Fix #7092: Add LooseCoupling rule - Peter Paul Bakker (@stokpop)
- #7103: [java] UnnecessaryVarargsArrayCreation: add regression tests for #5069 - Yuriy Tumanov (@Eljees)
- #7104: [java] Fix #5159: UnusedAssignment: an assert statement may not run - Yuriy Tumanov (@Eljees)
- #7105: [java] Fix #4815: ExceptionAsFlowControl: stop at a lambda body - Yuriy Tumanov (@Eljees)
- #7109: [java] Fix #5158: SingletonClassReturningNewInstance: a local holding the existing instance is not new - Yuriy Tumanov (@Eljees)
- #7110: [groovy] Fix #7100: CPD fails on GStrings ending in an interpolated variable - anying (@anyingiit)
- #7112: [doc] Use Markdown admonitions - Zbynek Konecny (@zbynek)
- #7115: [plsql] Fix #6609: Parse parenthesized arithmetic comparisons - Burak Kalaycı (@kalayciburak)
- #7118: [java] Fix #7117: ExceptionAsFlowControl: a throw in a lambda invoked by the method it is passed to - Yuriy Tumanov (@Eljees)
- #7121: [java] Fix #7120: NonThreadSafeSingleton NoSuchElementException - Sören Glimm (@UncleOwen)
- #7122: [java] Remove unused ctConstIfNotNull method from ASTExpression.ConstResult - Sören Glimm (@UncleOwen)
- #7123: [core] Tokens: Add asserts - start of a location is never after the end of the location - Sören Glimm (@UncleOwen)
- #7129: [java] Fix #7119: SimplifiableTestAssertion: Report more cases - Akhil-1527 (@Akhil-1527)
- #7130: [core] Include XML validation details in ruleset loading errors - Noor Ahmadi (@noor-ahmadi)
- #7131: [apex] Fix #5082: Allow “Schema.” in “EagerlyLoadedDescribeSObjectResult” - Marek Madejski (@TrangOul)
- #7132: [java] Prepare deprecation of asCtx in java-errorprone (part of #4814) - Sören Glimm (@UncleOwen)
- #7138: [java] Reset CPD constructor detection for each file - Noor Ahmadi (@noor-ahmadi)
- #7139: [core] chore: Replace most of IOUtil with commons-io - Andreas Dangel (@adangel)
- #7154: Fix line endings of mwnw.cmd - Sören Glimm (@UncleOwen)
- #7157: [core] Fix #7156: Analysis cache fails with ZipException on invalid archive - Peter Paul Bakker (@stokpop)
- #7158: [java] Fix #7145: void compatibility of parenthesized lambda bodies - Noor Ahmadi (@noor-ahmadi)
- #7160: [java] Fix #7137: InvalidLogMessageFormat: handle unresolved exception type (incomplete auxclasspath) - Kaustubh Abhinand (@KaustAbhinand)
- #7161: [java] Fix #7151: Apply the comb rule to unqualified method calls - sary (@saryn17)
- #7162: [java] Fix #7150: type of numeric conditionals with byte, short or char operands - sary (@saryn17)
- #7163: [java] Fix #7146, #7149: Loose invocation conversion and the most specific check for boxing - sary (@saryn17)
- #7164: [java] Fix #7148: Allow boxing of lambda and method reference results in the strict phase - sary (@saryn17)
- #7165: [kotlin] Suppress empty-list attribute values in tree dump tests - Peter Paul Bakker (@stokpop)
- #7167: [html] Fix #7166: off-by-one error in LineNumbers.java - Sören Glimm (@UncleOwen)
- #7169: chore: Ensure deprecated items are annotated with @Deprecated - Andreas Dangel (@adangel)
- #7170: chore: Replace java.version with maven.compiler.release in pom files - Andreas Dangel (@adangel)
- #7173: [tests] Remove flow control from tests - Zbynek Konecny (@zbynek)
- #7177: [matlab] Fix #2258: Handle literal backslashes in character vectors - subotac (@subotac)
- #7193: [java] Fix #6409: UnnecessaryCast false positive for anonymous class - Yang Bai (@ybai08)
- #7199: [java] Fix #6546: Consolidate the Vector replacement rules - João Gabriel Alves Junior (@Gabrieljr42)
- #7203: [java] Fix #4576: UseShortArrayInitializer false positive with arrays of parameterized types - markxu (@markjoin123)
- #7219: [java] Fix #7213: UnusedPrivateMethod/UnusedPrivateField with qualified MethodSource/FieldSource references - leeshengis (@leeshengis)
- #7224: [plsql] Fix #7223: Deprecate AST node ASTKEYWORD_UNRESERVED - Andreas Dangel (@adangel)
- #7230: [core] Remove ShortFilenameUtil.java - Sören Glimm (@UncleOwen)
- #7232: [core] Remove more unused code (FileFinder.java, FileExtensionFilter.java, PredicateUtil.getFileExtensionFilter()) - Sören Glimm (@UncleOwen)
- #7259: [core] Don’t follow symlinks in FileCollector - Andreas Dangel (@adangel)
- #7260: [core] HTMLRenderers: Properly escape rule name and externalInfoUrl - Andreas Dangel (@adangel)
- #7261: [core] Disallow external entity expansions/DTD in XML parsing - Andreas Dangel (@adangel)
- #7262: [core] Fix missing escaping in CSV renderers - Andreas Dangel (@adangel)
