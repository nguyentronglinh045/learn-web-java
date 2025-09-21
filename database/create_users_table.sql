-- Create Users table for WebJAVA application
-- Server: DOAN-XEM
-- Database: WebJAVA

USE WebJAVA;
GO

-- Drop table if exists (for testing purposes)
IF OBJECT_ID('Users', 'U') IS NOT NULL
    DROP TABLE Users;
GO

-- Create Users table
CREATE TABLE Users (
    id NVARCHAR(50) PRIMARY KEY,
    username NVARCHAR(50) NOT NULL UNIQUE,
    email NVARCHAR(100) NOT NULL UNIQUE,
    fullname NVARCHAR(100) NOT NULL,
    password NVARCHAR(255) NOT NULL, -- BCrypt hashed password
    avatar NVARCHAR(255) NULL,
    roleid INT NOT NULL DEFAULT 1, -- 1: User, 2: Admin
    phone NVARCHAR(20) NULL,
    createdday DATETIME2 NOT NULL DEFAULT GETDATE()
);
GO

-- Create indexes for better performance
CREATE INDEX IX_Users_Username ON Users(username);
CREATE INDEX IX_Users_Email ON Users(email);
CREATE INDEX IX_Users_RoleId ON Users(roleid);
GO

-- Insert sample admin user (password: admin123)
-- BCrypt hash for 'admin123': $2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi
INSERT INTO Users (id, username, email, fullname, password, roleid, phone, createdday)
VALUES (
    NEWID(),
    'admin',
    'admin@webjava.com',
    'System Administrator',
    '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi',
    2, -- Admin role
    '0123456789',
    GETDATE()
);
GO

-- Insert sample regular user (password: user123)
-- BCrypt hash for 'user123': $2a$10$5O4/sD5cN8rk3Ks7aGPx9eDYYtksqXFJQGXgOl6R3vQI1nY.fF5.2
INSERT INTO Users (id, username, email, fullname, password, roleid, phone, createdday)
VALUES (
    NEWID(),
    'user',
    'user@webjava.com',
    'Test User',
    '$2a$10$5O4/sD5cN8rk3Ks7aGPx9eDYYtksqXFJQGXgOl6R3vQI1nY.fF5.2',
    1, -- Regular user role
    '0987654321',
    GETDATE()
);
GO

-- Create Roles table for reference (optional)
IF OBJECT_ID('Roles', 'U') IS NOT NULL
    DROP TABLE Roles;
GO

CREATE TABLE Roles (
    id INT PRIMARY KEY,
    name NVARCHAR(50) NOT NULL,
    description NVARCHAR(255)
);
GO

INSERT INTO Roles (id, name, description) VALUES 
(1, 'User', 'Regular user with basic permissions'),
(2, 'Admin', 'Administrator with full permissions');
GO

-- Verify data
SELECT 
    username,
    email,
    fullname,
    roleid,
    phone,
    createdday
FROM Users;
GO

SELECT COUNT(*) as TotalUsers FROM Users;
GO

PRINT 'Users table created successfully with sample data!';
PRINT 'Default users:';
PRINT '  - admin / admin123 (Admin)';
PRINT '  - user / user123 (User)';