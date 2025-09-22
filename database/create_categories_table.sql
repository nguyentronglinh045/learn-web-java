-- SQL Script for Categories table with image support
-- Database: SQL Server

-- Create database if not exists
USE master;
GO

IF NOT EXISTS (SELECT * FROM sys.databases WHERE name = 'WebJAVA')
BEGIN
    CREATE DATABASE WebJAVA;
END
GO

USE WebJAVA;
GO

-- Drop table if exists (for clean installation)
IF OBJECT_ID('dbo.Categories', 'U') IS NOT NULL
BEGIN
    DROP TABLE dbo.Categories;
END
GO

-- Create Categories table
CREATE TABLE Categories (
    id NVARCHAR(50) PRIMARY KEY,
    name NVARCHAR(100) NOT NULL,
    description NVARCHAR(500),
    image NVARCHAR(255),
    status BIT NOT NULL DEFAULT 1,
    createdDate DATETIME2 NOT NULL DEFAULT GETDATE(),
    updatedDate DATETIME2 NOT NULL DEFAULT GETDATE()
);
GO

-- Create indexes for better performance
CREATE INDEX IX_Categories_Name ON Categories(name);
CREATE INDEX IX_Categories_Status ON Categories(status);
CREATE INDEX IX_Categories_CreatedDate ON Categories(createdDate DESC);
GO

-- Insert sample data
INSERT INTO Categories (id, name, description, image, status, createdDate, updatedDate) VALUES
(NEWID(), N'Technology', N'Latest technology trends and gadgets', NULL, 1, GETDATE(), GETDATE()),
(NEWID(), N'Fashion', N'Fashion and style trends', NULL, 1, GETDATE(), GETDATE()),
(NEWID(), N'Food & Beverage', N'Delicious food and drinks', NULL, 1, GETDATE(), GETDATE()),
(NEWID(), N'Travel', N'Travel destinations and tips', NULL, 1, GETDATE(), GETDATE()),
(NEWID(), N'Health & Fitness', N'Health and fitness tips', NULL, 0, GETDATE(), GETDATE());
GO

-- Create trigger to automatically update updatedDate
CREATE TRIGGER TR_Categories_UpdateDate
ON Categories
AFTER UPDATE
AS
BEGIN
    SET NOCOUNT ON;
    
    UPDATE Categories 
    SET updatedDate = GETDATE()
    FROM Categories c
    INNER JOIN inserted i ON c.id = i.id;
END
GO

-- Verify table creation and data
SELECT 
    TABLE_NAME,
    COLUMN_NAME,
    DATA_TYPE,
    IS_NULLABLE,
    CHARACTER_MAXIMUM_LENGTH
FROM INFORMATION_SCHEMA.COLUMNS
WHERE TABLE_NAME = 'Categories'
ORDER BY ORDINAL_POSITION;
GO

SELECT COUNT(*) as 'Total Categories' FROM Categories;
GO

SELECT * FROM Categories ORDER BY createdDate DESC;
GO

PRINT 'Categories table created successfully with sample data!';