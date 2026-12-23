-- Enable pgvector
CREATE EXTENSION IF NOT EXISTS vector;

-- Enable metadata support
CREATE EXTENSION IF NOT EXISTS hstore;

-- Enable UUID generation
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";