ALTER TABLE project_memberships
ADD CONSTRAINT chk_project_membership_role
CHECK (project_role IN ('OWNER', 'ADMIN', 'MEMBER', 'VIEWER'));