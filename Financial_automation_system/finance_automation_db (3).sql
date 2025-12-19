-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Dec 19, 2025 at 09:31 AM
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.0.30

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `finance_automation_db`
--

-- --------------------------------------------------------

--
-- Table structure for table `account`
--

CREATE TABLE `account` (
  `AccountID` int(11) NOT NULL,
  `AccountHolderID` int(11) NOT NULL,
  `AccountNumber` varchar(50) NOT NULL,
  `AccountType` enum('Savings','Current','Fixed Deposit') NOT NULL,
  `Balance` decimal(15,2) DEFAULT 0.00,
  `Status` enum('Active','Inactive','Closed') DEFAULT 'Active',
  `CreatedAt` timestamp NOT NULL DEFAULT current_timestamp(),
  `UpdatedAt` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `account`
--

INSERT INTO `account` (`AccountID`, `AccountHolderID`, `AccountNumber`, `AccountType`, `Balance`, `Status`, `CreatedAt`, `UpdatedAt`) VALUES
(2, 1, 'ACC123456789', 'Savings', 1400.00, 'Active', '2025-10-31 08:53:56', '2025-11-26 08:05:32'),
(3, 1, 'ACC234567891', 'Savings', 4000.00, 'Active', '2025-10-31 15:21:47', '2025-11-26 08:05:53'),
(4, 1, 'ACC345678912', 'Savings', 6000.00, 'Active', '2025-11-02 12:39:05', '2025-11-26 08:06:09'),
(5, 1, 'ACC456789123', 'Savings', 800.00, 'Active', '2025-11-26 07:20:10', '2025-11-26 08:06:34'),
(6, 2, 'ACC1764144585922', 'Savings', 2000.00, 'Active', '2025-11-26 08:09:45', '2025-11-26 08:19:25'),
(7, 1, 'ACC1765961294794', 'Savings', 5700.00, 'Active', '2025-12-17 08:48:14', '2025-12-17 08:48:14');

-- --------------------------------------------------------

--
-- Table structure for table `accountholder`
--

CREATE TABLE `accountholder` (
  `AccountHolderID` int(11) NOT NULL,
  `Username` varchar(50) NOT NULL,
  `PasswordHash` varchar(255) NOT NULL,
  `Email` varchar(100) NOT NULL,
  `FullName` varchar(100) NOT NULL,
  `Role` enum('Admin','User') DEFAULT 'User',
  `CreatedAt` timestamp NOT NULL DEFAULT current_timestamp(),
  `UpdatedAt` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  `Status` enum('Active','Inactive') DEFAULT 'Active'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `accountholder`
--

INSERT INTO `accountholder` (`AccountHolderID`, `Username`, `PasswordHash`, `Email`, `FullName`, `Role`, `CreatedAt`, `UpdatedAt`, `Status`) VALUES
(1, 'admin', 'admin123', 'admin@finance.com', 'System Admin', 'Admin', '2025-10-31 06:38:22', '2025-10-31 06:38:22', 'Active'),
(2, 'Client', 'joo123', 'josiane@gmail.com', 'uwera Josiane', 'User', '2025-11-26 07:50:54', '2025-11-26 08:27:24', 'Active');

-- --------------------------------------------------------

--
-- Table structure for table `branch`
--

CREATE TABLE `branch` (
  `BranchID` int(11) NOT NULL,
  `BranchName` varchar(100) NOT NULL,
  `Address` text NOT NULL,
  `Phone` varchar(20) DEFAULT NULL,
  `Email` varchar(100) DEFAULT NULL,
  `ManagerName` varchar(100) DEFAULT NULL,
  `CreatedAt` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `branch`
--

INSERT INTO `branch` (`BranchID`, `BranchName`, `Address`, `Phone`, `Email`, `ManagerName`, `CreatedAt`) VALUES
(1, 'REMERA Branch', 'KIGALI', '07888888', 'rem@gmail.com', 'Erina Niyonsaba', '2025-10-31 15:34:57'),
(2, 'RWAMAGANA BRANCH', 'EAST', '078888999', 'RWM@GMAIL.COM', 'JEMIMA', '2025-11-26 07:26:58'),
(3, 'HUYE Branch', 'BUTARE', '07999999', 'huye@gmail.com', 'JOLIE', '2025-11-26 08:21:43');

-- --------------------------------------------------------

--
-- Table structure for table `card`
--

CREATE TABLE `card` (
  `CardID` int(11) NOT NULL,
  `AccountID` int(11) NOT NULL,
  `CardNumber` varchar(20) NOT NULL,
  `CardType` enum('Debit','Credit') NOT NULL,
  `ExpiryDate` date NOT NULL,
  `CVV` varchar(3) NOT NULL,
  `Status` enum('Active','Inactive','Blocked','Expired') DEFAULT 'Active',
  `IssuedDate` date NOT NULL,
  `DailyLimit` decimal(10,2) DEFAULT 50000.00
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `card`
--

INSERT INTO `card` (`CardID`, `AccountID`, `CardNumber`, `CardType`, `ExpiryDate`, `CVV`, `Status`, `IssuedDate`, `DailyLimit`) VALUES
(1, 2, '5888151163695922', 'Debit', '2028-10-01', '924', 'Active', '2025-10-31', 50000.00);

-- --------------------------------------------------------

--
-- Table structure for table `loan`
--

CREATE TABLE `loan` (
  `LoanID` varchar(50) NOT NULL,
  `AccountHolderID` int(11) NOT NULL,
  `LoanType` enum('Personal Loan','Business Loan','Mortgage','Education Loan') NOT NULL,
  `Amount` decimal(15,2) NOT NULL,
  `InterestRate` decimal(5,2) NOT NULL,
  `Duration` int(11) NOT NULL,
  `StartDate` date NOT NULL,
  `Status` enum('Pending','Approved','Rejected','Active','Completed','Defaulted') DEFAULT 'Pending',
  `CreatedAt` timestamp NOT NULL DEFAULT current_timestamp(),
  `UpdatedAt` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `loan`
--

INSERT INTO `loan` (`LoanID`, `AccountHolderID`, `LoanType`, `Amount`, `InterestRate`, `Duration`, `StartDate`, `Status`, `CreatedAt`, `UpdatedAt`) VALUES
('LN1761911390432', 1, 'Business Loan', 3000.00, 10.00, 5, '2025-10-31', 'Pending', '2025-10-31 11:49:50', '2025-10-31 11:49:50'),
('LN1761924333985', 1, 'Business Loan', 600.00, 10.00, 7, '2025-10-31', 'Pending', '2025-10-31 15:25:33', '2025-10-31 15:25:33');

-- --------------------------------------------------------

--
-- Table structure for table `loanpayment`
--

CREATE TABLE `loanpayment` (
  `PaymentID` int(11) NOT NULL,
  `LoanID` varchar(50) NOT NULL,
  `PaymentAmount` decimal(10,2) NOT NULL,
  `PaymentDate` date NOT NULL,
  `PrincipalAmount` decimal(10,2) NOT NULL,
  `InterestAmount` decimal(10,2) NOT NULL,
  `RemainingBalance` decimal(15,2) NOT NULL,
  `Status` enum('Pending','Completed','Late') DEFAULT 'Pending'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `transaction`
--

CREATE TABLE `transaction` (
  `TransactionID` int(11) NOT NULL,
  `AccountID` int(11) NOT NULL,
  `TransactionType` enum('Deposit','Withdrawal','Transfer','Payment') NOT NULL,
  `Amount` decimal(15,2) NOT NULL,
  `Description` text DEFAULT NULL,
  `TransactionDate` timestamp NOT NULL DEFAULT current_timestamp(),
  `ReferenceNumber` varchar(100) DEFAULT NULL,
  `Status` enum('Pending','Completed','Failed','Cancelled') DEFAULT 'Pending'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `transaction`
--

INSERT INTO `transaction` (`TransactionID`, `AccountID`, `TransactionType`, `Amount`, `Description`, `TransactionDate`, `ReferenceNumber`, `Status`) VALUES
(1, 3, 'Deposit', 3000.00, 'saving for future', '2025-10-31 15:23:39', NULL, 'Completed'),
(2, 2, 'Withdrawal', 600.00, 'business issue', '2025-11-02 12:41:06', NULL, 'Completed'),
(3, 6, 'Withdrawal', 5000.00, 'personal issue', '2025-11-26 08:19:25', NULL, 'Completed');

--
-- Indexes for dumped tables
--

--
-- Indexes for table `account`
--
ALTER TABLE `account`
  ADD PRIMARY KEY (`AccountID`),
  ADD UNIQUE KEY `AccountNumber` (`AccountNumber`),
  ADD KEY `idx_account_holder` (`AccountHolderID`),
  ADD KEY `idx_account_number` (`AccountNumber`);

--
-- Indexes for table `accountholder`
--
ALTER TABLE `accountholder`
  ADD PRIMARY KEY (`AccountHolderID`),
  ADD UNIQUE KEY `Username` (`Username`),
  ADD UNIQUE KEY `Email` (`Email`);

--
-- Indexes for table `branch`
--
ALTER TABLE `branch`
  ADD PRIMARY KEY (`BranchID`);

--
-- Indexes for table `card`
--
ALTER TABLE `card`
  ADD PRIMARY KEY (`CardID`),
  ADD UNIQUE KEY `CardNumber` (`CardNumber`),
  ADD KEY `idx_card_account` (`AccountID`);

--
-- Indexes for table `loan`
--
ALTER TABLE `loan`
  ADD PRIMARY KEY (`LoanID`),
  ADD KEY `idx_loan_holder` (`AccountHolderID`),
  ADD KEY `idx_loan_type` (`LoanType`);

--
-- Indexes for table `loanpayment`
--
ALTER TABLE `loanpayment`
  ADD PRIMARY KEY (`PaymentID`),
  ADD KEY `idx_payment_loan` (`LoanID`);

--
-- Indexes for table `transaction`
--
ALTER TABLE `transaction`
  ADD PRIMARY KEY (`TransactionID`),
  ADD KEY `idx_transaction_account` (`AccountID`),
  ADD KEY `idx_transaction_date` (`TransactionDate`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `account`
--
ALTER TABLE `account`
  MODIFY `AccountID` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=8;

--
-- AUTO_INCREMENT for table `accountholder`
--
ALTER TABLE `accountholder`
  MODIFY `AccountHolderID` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT for table `branch`
--
ALTER TABLE `branch`
  MODIFY `BranchID` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT for table `card`
--
ALTER TABLE `card`
  MODIFY `CardID` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `loanpayment`
--
ALTER TABLE `loanpayment`
  MODIFY `PaymentID` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `transaction`
--
ALTER TABLE `transaction`
  MODIFY `TransactionID` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `account`
--
ALTER TABLE `account`
  ADD CONSTRAINT `account_ibfk_1` FOREIGN KEY (`AccountHolderID`) REFERENCES `accountholder` (`AccountHolderID`) ON DELETE CASCADE;

--
-- Constraints for table `card`
--
ALTER TABLE `card`
  ADD CONSTRAINT `card_ibfk_1` FOREIGN KEY (`AccountID`) REFERENCES `account` (`AccountID`) ON DELETE CASCADE;

--
-- Constraints for table `loan`
--
ALTER TABLE `loan`
  ADD CONSTRAINT `loan_ibfk_1` FOREIGN KEY (`AccountHolderID`) REFERENCES `accountholder` (`AccountHolderID`) ON DELETE CASCADE;

--
-- Constraints for table `loanpayment`
--
ALTER TABLE `loanpayment`
  ADD CONSTRAINT `loanpayment_ibfk_1` FOREIGN KEY (`LoanID`) REFERENCES `loan` (`LoanID`) ON DELETE CASCADE;

--
-- Constraints for table `transaction`
--
ALTER TABLE `transaction`
  ADD CONSTRAINT `transaction_ibfk_1` FOREIGN KEY (`AccountID`) REFERENCES `account` (`AccountID`) ON DELETE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
