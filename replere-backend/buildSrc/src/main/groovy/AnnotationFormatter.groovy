import com.github.javaparser.JavaParser
import com.github.javaparser.ParserConfiguration
import com.github.javaparser.StaticJavaParser
import com.github.javaparser.ast.CompilationUnit
import com.github.javaparser.ast.NodeList
import com.github.javaparser.ast.body.*
import com.github.javaparser.ast.expr.AnnotationExpr
import com.github.javaparser.ast.nodeTypes.NodeWithAnnotations
import com.github.javaparser.printer.lexicalpreservation.LexicalPreservingPrinter

class AnnotationFormatter {

    private static final ParserConfiguration CONFIG =
            new ParserConfiguration().setLanguageLevel(ParserConfiguration.LanguageLevel.JAVA_21)

    private static final JavaParser PARSER = new JavaParser(CONFIG)

    private static final Map<String, Integer> CLASS_PRIORITY = [
            // Spring stereotype / configuration
            'Component': 0, 'Service': 0, 'Repository': 0, 'Controller': 0, 'RestController': 0,
            'RestControllerAdvice': 0, 'ControllerAdvice': 0, 'Configuration': 0,
            // Persistence
            'Entity': 10, 'Table': 11, 'MappedSuperclass': 11, 'Embeddable': 11, 'Inheritance': 11, 'DiscriminatorColumn': 11,
            // Routing
            'RequestMapping': 15,
            // Bean wiring
            'Autowired': 20, 'Qualifier': 21, 'Value': 21,
            // Validation
            'Validated': 30, 'Valid': 31,
            // Lombok
            'Getter': 90, 'Setter': 90, 'ToString': 90, 'EqualsAndHashCode': 90,
            'RequiredArgsConstructor': 91, 'AllArgsConstructor': 91, 'NoArgsConstructor': 91, 'Builder': 91, 'Data': 92,
    ]

    private static final Map<String, Integer> METHOD_PRIORITY = [
            // Declaration semantics
            'Override': 0, 'Deprecated': 1,
            // HTTP routing
            'RequestMapping': 10, 'GetMapping': 10, 'PostMapping': 10, 'PutMapping': 10, 'PatchMapping': 10, 'DeleteMapping': 10,
            // Exception handling
            'ExceptionHandler': 11,
            // Response shaping
            'ResponseStatus': 12, 'ResponseBody': 12, 'ModelAttribute': 13, 'InitBinder': 13,
            // Constructor injection
            'Autowired': 14,
            // Security
            'PreAuthorize': 20, 'PostAuthorize': 20, 'PreFilter': 20, 'PostFilter': 20, 'Secured': 20, 'RolesAllowed': 20, 'PermitAll': 20, 'DenyAll': 20,
            // Transactions
            'Transactional': 30,
            // Validation
            'Validated': 40,
            // Async / scheduling
            'Async': 50, 'Scheduled': 50,
            // Body-level
            'SuppressWarnings': 80,
            // Lombok
            'SneakyThrows': 90, 'Synchronized': 90,
    ]

    String format(String source) {
        CompilationUnit cu = PARSER.parse(source).getResult().orElseThrow()
        cu.findAll(ClassOrInterfaceDeclaration).each { reorder(it, CLASS_PRIORITY) }
        cu.findAll(EnumDeclaration).each { reorder(it, CLASS_PRIORITY) }
        cu.findAll(RecordDeclaration).each { reorder(it, CLASS_PRIORITY) }
        cu.findAll(MethodDeclaration).each { reorder(it, METHOD_PRIORITY) }
        cu.findAll(ConstructorDeclaration).each { reorder(it, METHOD_PRIORITY) }
        return cu.toString()
    }

    private static void reorder(NodeWithAnnotations<?> node, Map<String, Integer> priority) {
        List<AnnotationExpr> original = new ArrayList<>(node.getAnnotations())
        if (original.size() < 2) return
        List<AnnotationExpr> sorted = new ArrayList<>(original)
        sorted.sort { a, b ->
            int pa = priority.getOrDefault(a.nameAsString, Integer.MAX_VALUE)
            int pb = priority.getOrDefault(b.nameAsString, Integer.MAX_VALUE)
            pa <=> pb
        }
        boolean changed = false
        for (int i = 0; i < original.size(); i++) {
            if (!original[i].is(sorted[i])) { changed = true; break }
        }
        if (!changed) return
        node.setAnnotations(new NodeList<AnnotationExpr>())
        sorted.each { node.addAnnotation(it) }
    }
}