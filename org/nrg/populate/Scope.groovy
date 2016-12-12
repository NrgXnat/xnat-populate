package org.nrg.populate

import com.fasterxml.jackson.databind.node.TextNode

class Scope {
    private String project, subject, session, scan

    public Scope() {}

    public void setProject(Object project) {
        if (project instanceof String) this.project = project
        else if (project instanceof TextNode) this.project = project.asText()
        else if (project == null) this.project = null
        else throw new RuntimeException("Unexpected object type for project: ${project.getClass().getSimpleName()}")
        subject = null // Setting project should null out previous subfields
        session = null
        scan = null
    }

    public void setSubject(Object subject) {
        if (subject instanceof String) this.subject = subject
        else if (subject instanceof TextNode) this.subject = subject.asText()
        else if (subject == null) this.subject = null
        else throw new RuntimeException("Unexpected object type for subject: ${subject.getClass().getSimpleName()}")
        session = null
        scan = null
    }

    public void setSession(Object session) {
        if (session instanceof String) this.session = session
        else if (session instanceof TextNode) this.session = session.asText()
        else if (session == null) this.session = null
        else throw new RuntimeException("Unexpected object type for session: ${session.getClass().getSimpleName()}")
        scan = null
    }

    public void setScan(Object scan) {
        if (scan instanceof String) this.scan = scan
        else if (scan instanceof TextNode) this.scan = scan.asText()
        else if (scan == null) this.scan = null
        else throw new RuntimeException("Unexpected object type for scan: ${scan.getClass().getSimpleName()}")
    }

    public String getProject() {
        return project
    }

    public String getSubject() {
        return subject
    }

    public String getSession() {
        return session
    }

    public String getScan() {
        return scan
    }

}
