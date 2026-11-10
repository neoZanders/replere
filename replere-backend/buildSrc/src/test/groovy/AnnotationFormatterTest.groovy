import org.junit.jupiter.api.Test

import static org.junit.jupiter.api.Assertions.*

class AnnotationFormatterTest {

    private final AnnotationFormatter formatter = new AnnotationFormatter()

    @Test
    void 'class annotations are reordered stereotype then persistence then lombok'() {
        String input = '''
@NoArgsConstructor
@Getter
@Table(name = "recipes")
@Entity
@Service
public class Recipe {}
'''
        String output = formatter.format(input)

        assertOrder(output, ['@Service', '@Entity', '@Table', '@Getter', '@NoArgsConstructor'])
    }

    @Test
    void 'record annotations are reordered'() {
        String input = '''
@NoArgsConstructor
@Entity
public record RecipeDto() {}
'''
        String output = formatter.format(input)

        assertOrder(output, ['@Entity', '@NoArgsConstructor'])
    }

    @Test
    void 'unknown annotations are placed after known ones preserving relative order'() {
        String input = '''
@CustomA
@Entity
@CustomB
public class Recipe {}
'''
        String output = formatter.format(input)

        assertOrder(output, ['@Entity', '@CustomA', '@CustomB'])
    }

    @Test
    void 'method annotations are reordered override then security then transactional'() {
        String input = '''
public class Recipe {
    @Transactional
    @PreAuthorize("hasRole('USER')")
    @Override
    public void adjust() {}
}
'''
        String output = formatter.format(input)

        assertOrder(output, ['@Override', '@PreAuthorize', '@Transactional'])
    }

    @Test
    void 'mapping annotations are grouped before exception handlers'() {
        String input = '''
public class Handler {
    @ExceptionHandler
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @PostMapping("/register")
    public void register() {}
}
'''
        String output = formatter.format(input)

        assertOrder(output, ['@PostMapping', '@ExceptionHandler', '@ResponseStatus'])
    }

    @Test
    void 'constructor annotations are reordered'() {
        String input = '''
public class RecipeService {
    @Deprecated
    @Autowired
    public RecipeService() {}
}
'''
        String output = formatter.format(input)

        assertOrder(output, ['@Deprecated', '@Autowired'])
    }

    @Test
    void 'already ordered class annotations stay in the same order'() {
        String input = '''
@Entity
@Table(name = "recipes")
@Getter
public class Recipe {}
'''
        String output = formatter.format(input)
        assertOrder(output, ['@Entity', '@Table', '@Getter'])
    }

    @Test
    void 'single annotation is preserved'() {
        String input = '''
@Entity
public class Recipe {}
'''
        String output = formatter.format(input)
        assertOrder(output, ['@Entity'])
        assertTrue(output.contains('class Recipe'))
    }

    @Test
    void 'no annotations is preserved'() {
        String input = '''
public class Recipe {}
'''
        String output = formatter.format(input)
        assertTrue(output.contains('class Recipe'))
        assertFalse(output.contains('@'))
    }

    @Test
    void 'running twice produces the same result'() {
        String input = '''
@NoArgsConstructor
@Table(name = "recipes")
@Entity
public class Recipe {}
'''
        String once = formatter.format(input)
        String twice = formatter.format(once)
        assertEquals(once, twice)
    }

    @Test
    void 'annotation arguments are preserved semantically'() {
        String input = '''
@NoArgsConstructor
@Table(name = "recipes", schema = "public", uniqueConstraints = @UniqueConstraint(columnNames = {"a", "b"}))
public class Recipe {}
'''
        String output = formatter.format(input)

        assertOrder(output, ['@Table', '@NoArgsConstructor'])
        assertTrue(output.contains('"recipes"'))
        assertTrue(output.contains('"public"'))
        assertTrue(output.contains('"a"'))
        assertTrue(output.contains('"b"'))
        assertTrue(output.contains('@UniqueConstraint'))
    }

    @Test
    void 'multiple annotations on the same line are reordered'() {
        String input = '''
@NoArgsConstructor @Entity @Getter
public class Recipe {}
'''
        String output = formatter.format(input)

        int entity = output.indexOf('@Entity')
        int noargs = output.indexOf('@NoArgsConstructor')
        int getter = output.indexOf('@Getter')

        assertTrue(entity >= 0 && entity < getter, "Entity before Getter")
        assertTrue(getter < noargs, "Getter before NoArgsConstructor (per priority map: Getter=90, NoArgsConstructor=91)")
    }

    private static void assertOrder(String source, List<String> expectedOrder) {
        int previous = -1
        expectedOrder.each { annotation ->
            int index = source.indexOf(annotation)
            assertTrue(index >= 0, "Missing annotation: ${annotation} in:\n${source}")
            assertTrue(index > previous, "Expected ${annotation} after previous, but order was wrong in:\n${source}")
            previous = index
        }
    }
}