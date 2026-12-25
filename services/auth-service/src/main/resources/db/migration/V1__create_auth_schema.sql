CREATE TABLE users (
                       id UUID PRIMARY KEY,
                       email VARCHAR(255) NOT NULL UNIQUE,
                       password_hash VARCHAR(255) NOT NULL,
                       full_name VARCHAR(150) NOT NULL,
                       enabled BOOLEAN NOT NULL DEFAULT TRUE,
                       created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE roles (
                       id UUID PRIMARY KEY,
                       name VARCHAR(30) NOT NULL UNIQUE
);

CREATE TABLE user_roles (
                            user_id UUID NOT NULL,
                            role_id UUID NOT NULL,
                            PRIMARY KEY (user_id, role_id),
                            CONSTRAINT fk_user_roles_user
                                FOREIGN KEY (user_id) REFERENCES users(id),
                            CONSTRAINT fk_user_roles_role
                                FOREIGN KEY (role_id) REFERENCES roles(id)
);

CREATE TABLE instructor_profiles (
                                     user_id UUID PRIMARY KEY,
                                     bio TEXT,
                                     areas_of_expertise TEXT,
                                     approval_status VARCHAR(30) NOT NULL DEFAULT 'DRAFT',
                                     submitted_at TIMESTAMP WITH TIME ZONE,
                                     reviewed_at TIMESTAMP WITH TIME ZONE,
                                     reviewed_by UUID,
                                     rejection_reason TEXT,

                                     CONSTRAINT fk_instructor_profiles_user
                                         FOREIGN KEY (user_id) REFERENCES users(id),

                                     CONSTRAINT fk_instructor_profiles_reviewer
                                         FOREIGN KEY (reviewed_by) REFERENCES users(id),

                                     CONSTRAINT chk_instructor_approval_status
                                         CHECK (approval_status IN ('DRAFT', 'PENDING', 'APPROVED', 'REJECTED'))
);

CREATE TABLE instructor_documents (
                                      id UUID PRIMARY KEY,
                                      instructor_user_id UUID NOT NULL,
                                      document_type VARCHAR(40) NOT NULL,
                                      object_key VARCHAR(500) NOT NULL,
                                      original_filename VARCHAR(255) NOT NULL,
                                      content_type VARCHAR(100) NOT NULL,
                                      file_size BIGINT NOT NULL,
                                      uploaded_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                      CONSTRAINT fk_instructor_documents_profile
                                          FOREIGN KEY (instructor_user_id)
                                              REFERENCES instructor_profiles(user_id),

                                      CONSTRAINT uk_instructor_document_type
                                          UNIQUE (instructor_user_id, document_type),

                                      CONSTRAINT chk_instructor_document_type
                                          CHECK (document_type IN (
                                                                   'ACADEMIC_TRANSCRIPT',
                                                                   'CV',
                                                                   'LETTER_OF_INTEREST'
                                              )),

                                      CONSTRAINT chk_instructor_document_file_size
                                          CHECK (file_size > 0 AND file_size <= 10485760)
);

INSERT INTO roles (id, name) VALUES
                                 (gen_random_uuid(), 'STUDENT'),
                                 (gen_random_uuid(), 'INSTRUCTOR'),
                                 (gen_random_uuid(), 'ADMIN');
