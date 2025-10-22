-- V1: Final Initial Schema with Rich Domain Model
-- ----------------------------------------------------------------------
-- Design notes:
--  • Business logic for overlap/conflict detection is handled at the application level.
--  • Soft deletes use deleted_at TIMESTAMPTZ (absolute UTC timestamps).
--  • Hard deletes are rare and only for administrative cleanup.
--  • Referential integrity uses ON DELETE RESTRICT (DDD-consistent).
-- ----------------------------------------------------------------------

-- ----------------------------------------------------------------------
-- USERS TABLE
-- ----------------------------------------------------------------------
CREATE TABLE users (
                       id BIGSERIAL PRIMARY KEY,
                       email VARCHAR(255) NOT NULL,
                       name VARCHAR(255) NOT NULL,
                       role VARCHAR(50) NOT NULL, -- For authorization (e.g., USER, ADMIN)
                       created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                       updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                       created_by VARCHAR(255) NOT NULL,
                       updated_by VARCHAR(255) NOT NULL,
                       deleted_at TIMESTAMPTZ DEFAULT NULL,

                       CONSTRAINT uk_users_email UNIQUE (email)
);

CREATE INDEX idx_users_not_deleted
    ON users (deleted_at)
    WHERE deleted_at IS NULL;

-- ----------------------------------------------------------------------
-- MEETING_ROOMS TABLE
-- ----------------------------------------------------------------------
CREATE TABLE meeting_rooms (
                               id BIGSERIAL PRIMARY KEY,
                               name VARCHAR(255) NOT NULL,
                               location VARCHAR(255) NOT NULL, -- Physical location (e.g., "5th Floor, East Wing")
                               capacity INT NOT NULL CHECK (capacity > 0),
                               type VARCHAR(50) NOT NULL,
                               amenities JSONB NOT NULL DEFAULT '[]'::jsonb, -- Store features like ["projector", "whiteboard"]
                               created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                               updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                               created_by BIGINT NOT NULL,
                               updated_by BIGINT NOT NULL,
                               deleted_at TIMESTAMPTZ DEFAULT NULL,

                               CONSTRAINT uk_meeting_rooms_name UNIQUE (name),
                               CONSTRAINT fk_meeting_rooms_created_by
                                   FOREIGN KEY (created_by) REFERENCES users (id) ON DELETE RESTRICT,
                               CONSTRAINT fk_meeting_rooms_updated_by
                                   FOREIGN KEY (updated_by) REFERENCES users (id) ON DELETE RESTRICT
);

CREATE INDEX idx_meeting_rooms_not_deleted
    ON meeting_rooms (deleted_at)
    WHERE deleted_at IS NULL;

-- ----------------------------------------------------------------------
-- BOOKINGS TABLE
-- ----------------------------------------------------------------------
CREATE TABLE bookings (
                          id BIGSERIAL PRIMARY KEY,
                          title VARCHAR(255) NOT NULL, -- The purpose of the booking (e.g., "Project Sync")
                          status VARCHAR(50) NOT NULL, -- Lifecycle (e.g., CONFIRMED, CANCELLED)
                          start_time TIMESTAMP NOT NULL,
                          end_time   TIMESTAMP NOT NULL CHECK (end_time > start_time),
                          user_id BIGINT NOT NULL, -- The user for whom the booking is made
                          room_id BIGINT NOT NULL,
                          created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                          updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                          created_by BIGINT NOT NULL,
                          updated_by BIGINT NOT NULL,
                          deleted_at TIMESTAMPTZ DEFAULT NULL,

                          CONSTRAINT fk_bookings_user
                              FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE RESTRICT,
                          CONSTRAINT fk_bookings_room
                              FOREIGN KEY (room_id) REFERENCES meeting_rooms (id) ON DELETE RESTRICT,
                          CONSTRAINT fk_bookings_created_by
                              FOREIGN KEY (created_by) REFERENCES users (id) ON DELETE RESTRICT,
                          CONSTRAINT fk_bookings_updated_by
                              FOREIGN KEY (updated_by) REFERENCES users (id) ON DELETE RESTRICT
);

-- ----------------------------------------------------------------------
-- INDEXES
-- ----------------------------------------------------------------------
CREATE INDEX idx_bookings_user_id ON bookings (user_id);
CREATE INDEX idx_bookings_room_id ON bookings (room_id);

CREATE INDEX idx_bookings_not_deleted
    ON bookings (deleted_at)
    WHERE deleted_at IS NULL;

CREATE INDEX idx_bookings_room_time
    ON bookings (room_id, start_time, end_time)
    WHERE deleted_at IS NULL;