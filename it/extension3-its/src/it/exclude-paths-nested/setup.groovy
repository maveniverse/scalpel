/*
 * Copyright (c) Maveniverse Org.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v2.0
 * which accompanies this distribution, and is available at
 * https://www.eclipse.org/legal/epl-v20.html
 */

// Initialize git repo, create base branch, then add a nested .md file (excluded) and a source file in module-b
def dir = basedir

def exec = { String... args ->
    def proc = args.execute(null, dir)
    def out = new StringBuilder()
    def err = new StringBuilder()
    proc.waitForProcessOutput(out, err)
    if (proc.exitValue() != 0) {
        throw new RuntimeException("Command failed: ${args.join(' ')}\nstdout: $out\nstderr: $err")
    }
}

exec('git', 'init')
exec('git', 'config', 'user.email', 'test@test.com')
exec('git', 'config', 'user.name', 'Test')
exec('git', 'add', '.', ':!build.log')
exec('git', 'commit', '-m', 'initial')
exec('git', 'branch', 'base')

// Add a nested .md file inside module-a/docs (should be excluded by bare *.md pattern)
new File(dir, 'module-a/docs').mkdirs()
new File(dir, 'module-a/docs/guide.md').text = '# Guide'
// Add a source file in module-b (should NOT be excluded)
new File(dir, 'module-b/src/main/java').mkdirs()
new File(dir, 'module-b/src/main/java/Foo.java').text = 'public class Foo {}'
exec('git', 'add', '.', ':!build.log')
exec('git', 'commit', '-m', 'add nested doc and source to module-b')
