/*
 * Copyright (c) Maveniverse Org.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v2.0
 * which accompanies this distribution, and is available at
 * https://www.eclipse.org/legal/epl-v20.html
 */

// Initialize git repo, create base branch, then change ${lab.forks} property in the parent POM.
// The property is consumed only by a directly-declared <build><plugins> surefire entry — not
// in <pluginManagement>.  Scalpel must detect the effective plugin config change and select
// all child modules (issue #241).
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

// Change ${lab.forks} from 1 to 2 — only the property value changes; the plugin XML is untouched.
def pomFile = new File(dir, 'pom.xml')
def pomText = pomFile.text
pomText = pomText.replace('<lab.forks>1</lab.forks>', '<lab.forks>2</lab.forks>')
pomFile.text = pomText
exec('git', 'add', '.', ':!build.log')
exec('git', 'commit', '-m', 'change lab.forks from 1 to 2 (issue #241)')
