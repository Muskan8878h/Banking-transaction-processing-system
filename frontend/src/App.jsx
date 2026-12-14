import { useState } from "react";
import {
  ArrowDownLeft,
  ArrowLeftRight,
  ArrowUpRight,
  BadgeIndianRupee,
  BarChart3,
  Building2,
  CircleAlert,
  CreditCard,
  LayoutDashboard,
  LogOut,
  Plus,
  RefreshCw,
  Users,
  Wallet,
} from "lucide-react";
import api from "./api";
import "./App.css";

const emptyCustomer = {
  fullName: "",
  email: "",
  phone: "",
  address: "",
  username: "",
  password: "",
};

const emptyAccount = {
  customerId: "",
  accountType: "SAVINGS",
  initialBalance: "0",
};

const emptyOperation = {
  type: "DEPOSIT",
  accountId: "",
  receiverAccountNumber: "",
  amount: "",
};

const reportOptions = [
  {
    id: "topAccounts",
    title: "Top 10 Accounts",
    endpoint: "/api/reports/top-accounts",
  },
  {
    id: "failedTransactions",
    title: "Failed Transactions",
    endpoint: "/api/reports/failed-transactions",
  },
  {
    id: "dailyTransactions",
    title: "Daily Transaction Report",
    endpoint: "/api/reports/daily-transactions",
  },
  {
    id: "accountsAboveLimit",
    title: "Accounts Above 5 Transactions",
    endpoint: "/api/reports/accounts-above-limit",
    params: { minimumTransactions: 5 },
  },
];

// Extracts a useful message from an API error response.
const getErrorMessage = (error, fallback) => {
  const responseMessage =
    error.response?.data?.message ??
    error.response?.data?.detail ??
    error.response?.data?.error;

  return typeof responseMessage === "string" && responseMessage.length > 0
    ? responseMessage
    : fallback;
};

// Formats a balance with two decimal places.
const formatBalance = (value) =>
  Number(value ?? 0).toLocaleString(undefined, {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  });

// Replaces missing display values with a dash.
const displayValue = (value) =>
  value === null || value === undefined || value === "" ? "—" : String(value);

// Combines a customer name and account number for display.
const formatAccountIdentity = (customerName, accountNumber) => {
  const identity = [customerName, accountNumber]
    .filter((value) => typeof value === "string" && value.trim())
    .join(" · ");

  return identity || "—";
};

// Creates a unique ID for a transaction request.
const createTransactionId = () =>
  globalThis.crypto?.randomUUID?.() ??
  `TX-${Date.now()}-${Math.random().toString(16).slice(2)}`;

// Renders the banking workspace and manages its application actions.
function App() {
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [user, setUser] = useState(null);
  const [loginError, setLoginError] = useState("");
  const [isLoggingIn, setIsLoggingIn] = useState(false);

  const [activePage, setActivePage] = useState("Dashboard");
  const [customers, setCustomers] = useState([]);
  const [accounts, setAccounts] = useState([]);
  const [transactions, setTransactions] = useState([]);
  const [reports, setReports] = useState({});
  const [selectedReport, setSelectedReport] = useState(null);

  const [failedTransactions, setFailedTransactions] = useState([]);
  const [failedPageNumber, setFailedPageNumber] = useState(0);
  const [failedTotalPages, setFailedTotalPages] = useState(0);
  const [auditPageNumber, setAuditPageNumber] = useState(0);
  const [auditTotalPages, setAuditTotalPages] = useState(0);

  const [pageNumber, setPageNumber] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [pageError, setPageError] = useState("");
  const [notice, setNotice] = useState("");
  const [isLoading, setIsLoading] = useState(false);
  const [isSaving, setIsSaving] = useState(false);

  const [customerForm, setCustomerForm] = useState(emptyCustomer);
  const [accountForm, setAccountForm] = useState(emptyAccount);
  const [operationForm, setOperationForm] = useState(emptyOperation);



  const isAdmin = user?.roles?.includes("ROLE_ADMIN") ?? false;
  // Finds a loaded account by its database ID.
  const findAccountById = (accountId) =>
    accounts.find((account) => String(account.accountId) === String(accountId));

  // Loads customer records for the admin workspace.
  const loadCustomers = async () => {
    try {
      const response = await api.get("/api/customers");
      setCustomers(response.data);
      return response.data;
    } catch (error) {
      setPageError(
        getErrorMessage(error, "Unable to load customers. Please try again."),
      );
      return [];
    }
  };


// Loads one page of transaction history.
const loadTransactionPage = async (page = 0) => {
  setIsLoading(true);
  setPageError("");

  try {
    const response = await api.get(
      isAdmin ? "/api/transactions/page" : "/api/transactions/my/page",
      {
        params: {
          page,
          size: 10,
        },
      }
    );

    setTransactions(response.data.content);
    setPageNumber(response.data.number);
    setTotalPages(response.data.totalPages);

  } catch (error) {
    setPageError(
      getErrorMessage(error, "Unable to load transactions.")
    );
  } finally {
    setIsLoading(false);
  }
};



  const [auditRecords, setAuditRecords] = useState([]);

  // Loads one page of audit records.
  const loadAuditRecords = async (page = 0) => {
    setIsLoading(true);
    setPageError("");

    try {
      const response = await api.get("/api/audit", {
        params: { page, size: 20 },
      });
      setAuditRecords(response.data.content);
      setAuditPageNumber(response.data.number);
      setAuditTotalPages(response.data.totalPages);
    } catch (error) {
      setPageError(
        getErrorMessage(error, "Unable to load audit records.")
      );
    } finally {
      setIsLoading(false);
    }
  };

  // Loads all accounts available to the current user.
  const loadAccounts = async (admin = isAdmin) => {
    setIsLoading(true);
    setPageError("");

    try {
      const response = await api.get(
        admin ? "/api/accounts" : "/api/accounts/my",
      );
      setAccounts(response.data);
      setOperationForm((current) => ({
        ...current,
        accountId: current.accountId || String(response.data[0]?.accountId ?? ""),
      }));
      return response.data;
    } catch (error) {
      setPageError(
        getErrorMessage(error, "Unable to load accounts. Please try again."),
      );
      return [];
    } finally {
      setIsLoading(false);
    }
  };

  // Refreshes transaction history from its first page.
  const loadTransactions = async () => {
    await loadTransactionPage(0);
  };

  
  // Loads the selected admin report.
  const loadReport = async (report) => {
    setSelectedReport(report.id);
    setReports({});
    setIsLoading(true);
    setPageError("");

    try {
      const response = await api.get(
        report.endpoint,
        report.params ? { params: report.params } : undefined,
      );
      setReports({ [report.title]: response.data });
    } catch (error) {
      setPageError(
        getErrorMessage(error, `Unable to load ${report.title.toLowerCase()}.`),
      );
    } finally {
      setIsLoading(false);
    }
  };

// Loads one page of failed transaction records.
const loadFailedTransactions = async (page = failedPageNumber) => {
  setIsLoading(true);
  setPageError("");

  try {
    const response = await api.get("/api/failed-transactions", {
      params: { page, size: 20 },
    });

    setFailedTransactions(response.data.content);
    setFailedPageNumber(response.data.number);
    setFailedTotalPages(response.data.totalPages);

  } catch (error) {
    setPageError(
      getErrorMessage(
        error,
        "Unable to load failed transactions."
      )
    );
  } finally {
    setIsLoading(false);
  }
};


  // Authenticates the user and loads their initial workspace data.
  const handleLogin = async (event) => {
    event.preventDefault();
    setLoginError("");
    setIsLoggingIn(true);

    try {
      const response = await api.post("/api/auth/login", {
        username,
        password,
      });
      const loggedInUser = response.data;

      api.defaults.auth = { username, password };
      setUser(loggedInUser);
      setActivePage("Dashboard");

      const admin = loggedInUser.roles?.includes("ROLE_ADMIN") ?? false;
      if (admin) {
        await Promise.all([loadAccounts(true), loadCustomers()]);
      } else {
        await Promise.all([loadAccounts(false), loadTransactionPage(0)]);
      }
    } catch (error) {
      delete api.defaults.auth;
      setLoginError(
        error.response?.status === 401
          ? "The username or password is incorrect."
          : getErrorMessage(
              error,
              "Could not connect to the banking server. Check that the backend is running.",
            ),
      );
    } finally {
      setIsLoggingIn(false);
    }
  };

  // Navigates to a page and loads any data it needs.
  const openPage = async (page) => {
    setActivePage(page);
    setNotice("");
    setPageError("");

    if (page === "Customers") {
      await Promise.all([loadCustomers(), loadAccounts(true)]);
    } else if (page === "Accounts") {
      if (isAdmin) {
        await Promise.all([loadAccounts(), loadCustomers()]);
      } else {
        await loadAccounts();
      }
    } else if (page === "Transactions") {
      await loadTransactions();
    } else if (page === "Reports") {
      setSelectedReport(null);
      setReports({});
    } else if (page === "Failed Transactions") {
      await loadFailedTransactions();
    } else if (page === "Audit Trail") {
      await Promise.all([loadAuditRecords(), loadAccounts(true)]);
    }
  };

  // Updates the customer form field changed by the user.
  const handleCustomerChange = (event) => {
    setCustomerForm((current) => ({
      ...current,
      [event.target.name]: event.target.value,
    }));
  };

  // Creates a customer and its login credentials.
  const handleAddCustomer = async (event) => {
    event.preventDefault();
    setIsSaving(true);
    setPageError("");
    setNotice("");

    try {
      const response = await api.post("/api/customers/with-login", {
        customer: {
          fullName: customerForm.fullName.trim(),
          email: customerForm.email.trim(),
          phone: customerForm.phone.trim(),
          address: customerForm.address.trim(),
        },
        username: customerForm.username.trim(),
        password: customerForm.password,
      });
      setNotice(`Customer ${response.data.fullName} was added successfully.`);
      setCustomerForm(emptyCustomer);
      await loadCustomers();
    } catch (error) {
      setPageError(
        getErrorMessage(error, "Unable to add this customer. Check the details."),
      );
    } finally {
      setIsSaving(false);
    }
  };

  // Creates an account for the selected customer.
  const handleAddAccount = async (event) => {
    event.preventDefault();
    setIsSaving(true);
    setPageError("");
    setNotice("");

    try {
      const response = await api.post("/api/accounts/create", {
        customerId: Number(accountForm.customerId),
        accountType: accountForm.accountType,
        initialBalance: Number(accountForm.initialBalance),
      });
      setNotice(`Account ${response.data.accountNumber} was created.`);
      setAccountForm(emptyAccount);
      await loadAccounts();
    } catch (error) {
      setPageError(
        getErrorMessage(error, "Unable to create the account. Check the details."),
      );
    } finally {
      setIsSaving(false);
    }
  };


  // Changes an account's active status.
  const updateAccountStatus = async (accountId, status) => {
    try {
      await api.put(
        `/api/accounts/${accountId}/status`,
        { status }
      );

      setNotice(`Account status changed to ${status}`);
      await loadAccounts();
    } catch (error) {
      setPageError(
        getErrorMessage(error, "Status update failed.")
      );
    }
  };

  // Submits a deposit, withdrawal, or transfer request.
  const handleOperation = async (event) => {
    event.preventDefault();
    setIsSaving(true);
    setPageError("");
    setNotice("");

    const transactionId = createTransactionId();
    const amount = Number(operationForm.amount);

    try {
      let response;
      if (operationForm.type === "TRANSFER") {
        response = await api.post("/api/accounts/transfer", {
          transactionId,
          senderId: Number(operationForm.accountId),
          receiverAccountNumber:
            operationForm.receiverAccountNumber.trim(),
          amount,
        });
      } else {
        response = await api.post(
          `/api/accounts/${operationForm.accountId}/${operationForm.type.toLowerCase()}`,
          { transactionId, amount },
        );
      }

      setNotice(
        typeof response.data === "string"
          ? response.data
          : `${operationForm.type.toLowerCase()} completed successfully.`,
      );
      setOperationForm((current) => ({ ...current, amount: "" }));
      await loadAccounts();
      if (activePage === "Transactions") {
        await loadTransactions();
      }
    } catch (error) {
      setPageError(
        getErrorMessage(
          error,
          `Unable to complete the ${operationForm.type.toLowerCase()}.`,
        ),
      );
    } finally {
      setIsSaving(false);
    }
  };

  // Clears the current user session and workspace data.
  const handleLogout = () => {
    delete api.defaults.headers.common.Authorization;
    setUser(null);
    setUsername("");
    setPassword("");
    setCustomers([]);
    setAccounts([]);
    setTransactions([]);
    setReports({});
    setPageError("");
    setNotice("");
    setActivePage("Dashboard");
  };

  
    const navigation = [
    { label: "Dashboard", icon: LayoutDashboard },
    ...(isAdmin ? [{ label: "Customers", icon: Users }] : []),
    { label: "Accounts", icon: CreditCard },
    { label: "Transactions", icon: ArrowLeftRight },
    ...(isAdmin
      ? [
          { label: "Reports", icon: BarChart3 },
          { label: "Failed Transactions", icon: CircleAlert },
          { label: "Audit Trail", icon: RefreshCw },
        ]
      : []),
  ];


  if (!user) {
    return (
      <main className="login-page">
        <section className="login-card">
          <div className="brand-mark">
            <Building2 size={26} aria-hidden="true" />
          </div>
          <p className="eyebrow">BANK MANAGEMENT</p>
          <h1>Welcome back</h1>
          <p className="login-description">
            Sign in to securely access your banking workspace.
          </p>

          <form className="form-stack" onSubmit={handleLogin}>
            <label>
              Username
              <input
                autoComplete="username"
                name="username"
                value={username}
                onChange={(event) => setUsername(event.target.value)}
                placeholder="Enter your username"
                required
              />
            </label>
            <label>
              Password
              <input
                autoComplete="current-password"
                name="password"
                type="password"
                value={password}
                onChange={(event) => setPassword(event.target.value)}
                placeholder="Enter your password"
                required
              />
            </label>
            {loginError && <p className="message error">{loginError}</p>}
            <button className="button primary full-width" disabled={isLoggingIn}>
              {isLoggingIn ? "Signing in..." : "Sign in"}
            </button>
          </form>

          <p className="login-footnote">Your banking data stays protected.</p>
        </section>
      </main>
    );
  }

  const totalBalance = accounts.reduce(
    (total, account) => total + Number(account.balance ?? 0),
    0,
  );
  const activeAccounts = accounts.filter(
    (account) => account.status?.toUpperCase() === "ACTIVE",
  ).length;

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <button
          className="brand"
          onClick={() => openPage("Dashboard")}
          type="button"
        >
          <span className="brand-mark small">
            <Building2 size={21} aria-hidden="true" />
          </span>
          <span>
            <strong>BankEase</strong>
            <small>Management portal</small>
          </span>
        </button>

        <p className="nav-heading">WORKSPACE</p>
        <nav className="navigation" aria-label="Main navigation">
          {navigation.map(({ label, icon: Icon }) => (
            <button
              className={`nav-link ${activePage === label ? "selected" : ""}`}
              key={label}
              onClick={() => openPage(label)}
              type="button"
            >
              <Icon size={18} aria-hidden="true" />
              {label}
            </button>
          ))}
        </nav>

        <div className="sidebar-bottom">
          <div className="user-chip">
            <span className="avatar">{user.username?.[0]?.toUpperCase()}</span>
            <span className="user-details">
              <strong>{user.username}</strong>
              <small>{isAdmin ? "Administrator" : "Customer"}</small>
            </span>
          </div>
          <button className="nav-link logout-button" onClick={handleLogout}>
            <LogOut size={18} aria-hidden="true" />
            Sign out
          </button>
        </div>
      </aside>

      <main className="main-panel">
        <header className="topbar">
          <div>
            <p className="eyebrow">BANK MANAGEMENT SYSTEM</p>
            <h1>{activePage}</h1>
          </div>
          <div className="topbar-user">
            <span className="status-dot" />
            Signed in as <strong>{user.username}</strong>
          </div>
        </header>

        <div className="page-content">
          {pageError && (
            <div className="message error" role="alert">
              <CircleAlert size={18} aria-hidden="true" />
              {pageError}
            </div>
          )}
          {notice && (
            <div className="message success" role="status">
              {notice}
            </div>
          )}

          {activePage === "Dashboard" && (
            <section>
              <div className="welcome-row">
                <div>
                  <h2>Good to see you, {user.username}</h2>
                  <p>Here’s an overview of your banking workspace.</p>
                </div>
                <button
                  className="button secondary"
                  onClick={() => loadAccounts()}
                  disabled={isLoading}
                >
                  <RefreshCw size={16} aria-hidden="true" />
                  Refresh
                </button>
              </div>

              <div className="stat-grid">
                <article className="stat-card">
                  <div className="stat-icon blue">
                    <Wallet size={20} aria-hidden="true" />
                  </div>
                  <p>Total balance</p>
                  <strong>₹ {formatBalance(totalBalance)}</strong>
                  <small>Across {accounts.length} accounts</small>
                </article>
                <article className="stat-card">
                  <div className="stat-icon green">
                    <CreditCard size={20} aria-hidden="true" />
                  </div>
                  <p>Active accounts</p>
                  <strong>{activeAccounts}</strong>
                  <small>Available for transactions</small>
                </article>
                <article className="stat-card">
                  <div className="stat-icon violet">
                    {isAdmin ? (
                      <Users size={20} aria-hidden="true" />
                    ) : (
                      <BadgeIndianRupee size={20} aria-hidden="true" />
                    )}
                  </div>
                  <p>{isAdmin ? "Customers" : "Recent transactions"}</p>
                  <strong>
                    {isAdmin ? customers.length : transactions.length}
                  </strong>
                  <small>
                    {isAdmin
                      ? "Registered bank customers"
                      : "Loaded from your accounts"}
                  </small>
                </article>
              </div>

              <section className="panel">
                <div className="panel-heading">
                  <div>
                    <h2>Your accounts</h2>
                    <p>Account balances and current status</p>
                  </div>
                  <button
                    className="text-button"
                    onClick={() => openPage("Accounts")}
                  >
                    View accounts
                  </button>
                </div>
                <PaginatedList items={accounts}>
                  {(pageAccounts) => (
                    <AccountTable
                      accounts={pageAccounts}
                      isAdmin={isAdmin}
                      updateAccountStatus={updateAccountStatus}
                    />
                  )}
                </PaginatedList>
              </section>
            </section>
          )}

          {activePage === "Customers" && isAdmin && (
            <section className="content-grid">
              <section className="panel">
                <div className="panel-heading">
                  <div>
                    <h2>Customer directory</h2>
                    <p>{customers.length} registered customers</p>
                  </div>
                  <button
                    className="button secondary"
                    onClick={() =>
                      Promise.all([loadCustomers(), loadAccounts(true)])
                    }
                    disabled={isLoading}
                  >
                    <RefreshCw size={16} aria-hidden="true" />
                    Refresh
                  </button>
                </div>
                <PaginatedList items={customers}>
                  {(pageCustomers) => (
                    <CustomerTable
                      customers={pageCustomers}
                      accounts={accounts}
                    />
                  )}
                </PaginatedList>
              </section>

              <section className="panel">
                <div className="panel-heading">
                  <div>
                    <h2>Add a customer</h2>
                    <p>Creates customer details and a login together</p>
                  </div>
                </div>
                <form className="form-stack" onSubmit={handleAddCustomer}>
                  <label>
                    Full name
                    <input
                      name="fullName"
                      value={customerForm.fullName}
                      onChange={handleCustomerChange}
                      required
                    />
                  </label>
                  <label>
                    Email
                    <input
                      name="email"
                      type="email"
                      value={customerForm.email}
                      onChange={handleCustomerChange}
                      required
                    />
                  </label>
                  <label>
                    Phone
                    <input
                      name="phone"
                      type="tel"
                      value={customerForm.phone}
                      onChange={handleCustomerChange}
                      required
                    />
                  </label>
                  <label>
                    Address
                    <input
                      name="address"
                      value={customerForm.address}
                      onChange={handleCustomerChange}
                    />
                  </label>
                  <div className="form-row">
                    <label>
                      Login username
                      <input
                        name="username"
                        autoComplete="off"
                        value={customerForm.username}
                        onChange={handleCustomerChange}
                        required
                      />
                    </label>
                    <label>
                      Temporary password
                      <input
                        name="password"
                        type="password"
                        autoComplete="new-password"
                        minLength="8"
                        value={customerForm.password}
                        onChange={handleCustomerChange}
                        required
                      />
                    </label>
                  </div>
                  <button
                    className="button primary"
                    disabled={isSaving}
                    type="submit"
                  >
                    <Plus size={17} aria-hidden="true" />
                    {isSaving ? "Adding customer..." : "Add customer"}
                  </button>
                </form>
              </section>
            </section>
          )}

          {activePage === "Accounts" && (
            <section className="content-grid">
              <section className="panel">
                <div className="panel-heading">
                  <div>
                    <h2>Account overview</h2>
                    <p>
                      {accounts.length} account{accounts.length === 1 ? "" : "s"}
                    </p>
                  </div>
                  <button
                    className="button secondary"
                    onClick={() => loadAccounts()}
                    disabled={isLoading}
                  >
                    <RefreshCw size={16} aria-hidden="true" />
                    Refresh
                  </button>
                </div>
                <PaginatedList items={accounts}>
                  {(pageAccounts) => (
                    <AccountTable
                      accounts={pageAccounts}
                      isAdmin={isAdmin}
                      updateAccountStatus={updateAccountStatus}
                    />
                  )}
                </PaginatedList>
              </section>

              {isAdmin && (
                <section className="panel">
                  <div className="panel-heading">
                    <div>
                      <h2>Open an account</h2>
                      <p>Select a customer and starting balance</p>
                    </div>
                  </div>
                  <form className="form-stack" onSubmit={handleAddAccount}>
                    <label>
                      Customer
                      <select
                        value={accountForm.customerId}
                        onChange={(event) =>
                          setAccountForm((current) => ({
                            ...current,
                            customerId: event.target.value,
                          }))
                        }
                        required
                      >
                        <option value="">Select a customer</option>
                        {customers.map((customer) => (
                          <option key={customer.id} value={customer.id}>
                            {customer.fullName}
                          </option>
                        ))}
                      </select>
                    </label>
                    <label>
                      Account type
                      <select
                        value={accountForm.accountType}
                        onChange={(event) =>
                          setAccountForm((current) => ({
                            ...current,
                            accountType: event.target.value,
                          }))
                        }
                      >
                        <option value="SAVINGS">Savings</option>
                        <option value="CURRENT">Current</option>
                      </select>
                    </label>
                    <label>
                      Initial balance
                      <input
                        type="number"
                        min="0"
                        step="0.01"
                        value={accountForm.initialBalance}
                        onChange={(event) =>
                          setAccountForm((current) => ({
                            ...current,
                            initialBalance: event.target.value,
                          }))
                        }
                        required
                      />
                    </label>
                    <button
                      className="button primary"
                      disabled={isSaving || customers.length === 0}
                      type="submit"
                    >
                      <Plus size={17} aria-hidden="true" />
                      {isSaving ? "Creating account..." : "Create account"}
                    </button>
                    {customers.length === 0 && (
                      <p className="field-note">
                        Add a customer before opening an account.
                      </p>
                    )}
                  </form>
                </section>
              )}

              <section className="panel operation-panel">
                <div className="panel-heading">
                  <div>
                    <h2>Make a transaction</h2>
                    <p>Deposit, withdraw, or transfer funds</p>
                  </div>
                </div>
                <form className="operation-form" onSubmit={handleOperation}>
                  <label>
                    Operation
                    <select
                      value={operationForm.type}
                      onChange={(event) =>
                        setOperationForm((current) => ({
                          ...current,
                          type: event.target.value,
                        }))
                      }
                    >
                      <option value="DEPOSIT">Deposit</option>
                      <option value="WITHDRAW">Withdraw</option>
                      <option value="TRANSFER">Transfer</option>
                    </select>
                  </label>
                  <label>
                    {operationForm.type === "TRANSFER" ? "From account" : "Account"}
                    <select
                      value={operationForm.accountId}
                      onChange={(event) =>
                        setOperationForm((current) => ({
                          ...current,
                          accountId: event.target.value,
                          receiverAccountNumber: "",
                        }))
                      }
                      required
                    >
                      <option value="">Select an account</option>
                      {accounts.map((account) => (
                        <option
                          key={account.accountId}
                          value={account.accountId}
                        >
                          {formatAccountIdentity(
                            account.customer?.fullName,
                            account.accountNumber,
                          )}
                        </option>
                      ))}
                    </select>
                  </label>
                  {operationForm.type === "TRANSFER" && (
                    <label>
                      Recipient account number
                      {isAdmin ? (
                        <select
                          value={operationForm.receiverAccountNumber}
                          onChange={(event) =>
                            setOperationForm((current) => ({
                              ...current,
                              receiverAccountNumber: event.target.value,
                            }))
                          }
                          required
                        >
                          <option value="">Select destination</option>
                          {accounts
                            .filter(
                              (account) =>
                                String(account.accountId) !==
                                operationForm.accountId,
                            )
                            .map((account) => (
                              <option
                                key={account.accountNumber}
                                value={account.accountNumber}
                              >
                                {formatAccountIdentity(
                                  account.customer?.fullName,
                                  account.accountNumber,
                                )}
                              </option>
                            ))}
                        </select>
                      ) : (
                        <input
                          type="text"
                          value={operationForm.receiverAccountNumber}
                          onChange={(event) =>
                            setOperationForm((current) => ({
                              ...current,
                              receiverAccountNumber: event.target.value,
                            }))
                          }
                          placeholder="Enter the recipient's BANK account number"
                          required
                        />
                      )}
                    </label>
                  )}
                  <label>
                    Amount
                    <input
                      type="number"
                      min="0.01"
                      step="0.01"
                      value={operationForm.amount}
                      onChange={(event) =>
                        setOperationForm((current) => ({
                          ...current,
                          amount: event.target.value,
                        }))
                      }
                      required
                    />
                  </label>
                  <button
                    className="button primary"
                    disabled={isSaving || accounts.length === 0}
                    type="submit"
                  >
                    {operationForm.type === "DEPOSIT" && (
                      <ArrowDownLeft size={17} aria-hidden="true" />
                    )}
                    {operationForm.type === "WITHDRAW" && (
                      <ArrowUpRight size={17} aria-hidden="true" />
                    )}
                    {operationForm.type === "TRANSFER" && (
                      <ArrowLeftRight size={17} aria-hidden="true" />
                    )}
                    {isSaving ? "Processing..." : "Submit transaction"}
                  </button>
                </form>
              </section>
            </section>
          )}

          {activePage === "Transactions" && (
            <section className="panel">
              <div className="panel-heading">
                <div>
                  <h2>Transaction history</h2>
                  <p>
                    {isAdmin
                      ? "All transactions across the bank"
                      : "Transactions for your accounts"}
                  </p>
                </div>
                <button
                  className="button secondary"
                  onClick={loadTransactions}
                  disabled={isLoading}
                >
                  <RefreshCw size={16} aria-hidden="true" />
                  Refresh
                </button>
              </div>
              <TransactionTable transactions={transactions} />
              <PaginationControls
                pageNumber={pageNumber}
                totalPages={totalPages}
                onPageChange={loadTransactionPage}
                disabled={isLoading}
              />
            </section>
          )}


          {activePage === "Failed Transactions" && isAdmin && (
            <section className="panel">
              <div className="panel-heading">
                <div>
                  <h2>Failed Transactions</h2>
                  <p>All unsuccessful banking operations</p>
                </div>

                <button
                  className="button secondary"
                  onClick={() => loadFailedTransactions(failedPageNumber)}
                  disabled={isLoading}
                >
                  Refresh
                </button>
              </div>

              <div className="table-wrapper">
                <table>
                  <thead>
                    <tr>
                      <th>Transaction ID</th>
                      <th>Customer name</th>
                      <th>Account number</th>
                      <th>Failure Category</th>
                      <th>Reason</th>
                      <th>Date</th>
                    </tr>
                  </thead>

                  <tbody>
                    {failedTransactions.map((item) => (
                      <tr key={item.failureId}>
                        <td>{item.transactionId}</td>
                        <td>{displayValue(item.customerName)}</td>
                        <td>{displayValue(item.accountNumber)}</td>
                        <td>
                          <span className="status-pill failure">
                            {displayValue(item.failureCategory)}
                          </span>
                        </td>
                        <td>{item.failureReason}</td>
                        <td>{item.createdAt
                          ? new Date(item.createdAt).toLocaleString()
                          : "—"}
                        </td>
                      </tr>
                    ))}

                    {failedTransactions.length === 0 && (
                      <tr>
                        <td colSpan="6">
                          No failed transactions found.
                        </td>
                      </tr>
                    )}
                  </tbody>
                </table>
              </div>
              <PaginationControls
                pageNumber={failedPageNumber}
                totalPages={failedTotalPages}
                onPageChange={loadFailedTransactions}
                disabled={isLoading}
              />
            </section>
          )}


          {activePage === "Audit Trail" && isAdmin && (
            <section className="panel">
              <div className="panel-heading">
                <div>
                  <h2>Transaction Audit Trail</h2>
                  <p>Audit records, newest first</p>
                </div>
                <button
                  className="button secondary"
                  onClick={() => loadAuditRecords(auditPageNumber)}
                  disabled={isLoading}
                >
                  Refresh
                </button>
              </div>

              <div className="table-wrapper">
                <table>
                  <thead>
                    <tr>
                      <th>Transaction ID</th>
                      <th>Customer name</th>
                      <th>Account number</th>
                      <th>Action</th>
                      <th>Result</th>
                      <th>Reason</th>
                      <th>Thread</th>
                      <th>Date</th>
                    </tr>
                  </thead>

                  <tbody>
                    {auditRecords.map((audit) => (
                      <tr key={audit.auditId}>
                        <td>{audit.transactionId}</td>
                        <td>
                          {displayValue(
                            findAccountById(audit.accountId)?.customer?.fullName,
                          )}
                        </td>
                        <td>
                          {displayValue(
                            findAccountById(audit.accountId)?.accountNumber,
                          )}
                        </td>
                        <td>{audit.action}</td>
                        <td>{audit.result}</td>
                        <td>{audit.reason ?? "—"}</td>
                        <td>{audit.threadName ?? "—"}</td>
                        <td>{audit.createdAt
                          ? new Date(audit.createdAt).toLocaleString()
                          : "—"}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
              <PaginationControls
                pageNumber={auditPageNumber}
                totalPages={auditTotalPages}
                onPageChange={loadAuditRecords}
                disabled={isLoading}
              />
            </section>
          )}

          {activePage === "Reports" && isAdmin && (
            <section className="panel">
              <div className="panel-heading">
                <div>
                  <h2>Reports</h2>
                  <p>Select a report to load its data</p>
                </div>
              </div>

              <div className="report-actions" role="group" aria-label="Reports">
                {reportOptions.map((report) => (
                  <button
                    className={`button ${
                      selectedReport === report.id ? "primary" : "secondary"
                    }`}
                    disabled={isLoading}
                    key={report.id}
                    onClick={() => loadReport(report)}
                    type="button"
                  >
                    {report.title}
                  </button>
                ))}
              </div>

              {Object.entries(reports).map(([title, rows]) => (
                <div key={title}>
                  <div className="panel-heading">
                    <div>
                      <h2>{title}</h2>
                      <p>{rows.length} records</p>
                    </div>
                  </div>
                  <PaginatedList items={rows}>
                    {(pageRows) => <ReportTable rows={pageRows} />}
                  </PaginatedList>
                </div>
              ))}
              {Object.keys(reports).length === 0 && !isLoading && !pageError && (
                <p className="empty-state">
                  Choose a report above to view its data.
                </p>
              )}
            </section>
          )}

          {isLoading && <p className="loading-indicator">Loading data…</p>}
        </div>
      </main>
    </div>
  );
}

// Renders previous/next controls for a paginated list.
function PaginationControls({
  pageNumber,
  totalPages,
  onPageChange,
  disabled,
}) {
  return (
    <div className="pagination">
      <button
        className="button secondary"
        type="button"
        disabled={disabled || pageNumber <= 0}
        onClick={() => onPageChange(pageNumber - 1)}
      >
        Previous
      </button>
      <span>
        Page {totalPages === 0 ? 0 : pageNumber + 1} of {totalPages}
      </span>
      <button
        className="button secondary"
        type="button"
        disabled={disabled || pageNumber + 1 >= totalPages}
        onClick={() => onPageChange(pageNumber + 1)}
      >
        Next
      </button>
    </div>
  );
}

// Slices a list into pages and renders its pagination controls.
function PaginatedList({ items, pageSize = 10, children }) {
  const [page, setPage] = useState(0);
  const totalPages = Math.ceil(items.length / pageSize);
  const pageNumber = Math.min(page, Math.max(totalPages - 1, 0));
  const pageItems = items.slice(pageNumber * pageSize, (pageNumber + 1) * pageSize);

  return (
    <>
      {children(pageItems)}
      {totalPages > 1 && (
        <PaginationControls
          pageNumber={pageNumber}
          totalPages={totalPages}
          onPageChange={setPage}
        />
      )}
    </>
  );
}

// Renders account rows and administrator status actions.
function AccountTable({
  accounts,
  isAdmin,
  updateAccountStatus,
}) {
  return (
    <div className="table-scroll">
      <table>
        <thead>
          <tr>
            <th>Account number</th>
            <th>Customer name</th>
            <th>Type</th>
            <th>Balance</th>
            <th>Status</th>
            <th>Action</th>
          </tr>
        </thead>
        <tbody>
          {accounts.map((account) => (
            <tr key={account.accountId}>
              <td>
                <strong>{displayValue(account.accountNumber)}</strong>
              </td>
              <td>{displayValue(account.customer?.fullName)}</td>
              <td>{displayValue(account.accountType)}</td>
              <td>₹ {formatBalance(account.balance)}</td>
              <td>
                <span
                  className={`status-pill ${
                    account.status?.toUpperCase() === "INACTIVE"
                      ? "inactive"
                      : ""
                  }`}
                >
                  {displayValue(account.status)}
                </span>
              </td>
              <td>
                {isAdmin && (
                  <button
                    className="button secondary"
                    onClick={() =>
                      updateAccountStatus(
                        account.accountId,
                        account.status === "ACTIVE"
                          ? "INACTIVE"
                          : "ACTIVE"
                      )
                    }
                  >
                    {account.status === "ACTIVE"
                      ? "Deactivate"
                      : "Activate"}
                  </button>
                )}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

// Renders customer details with their linked account numbers.
function CustomerTable({ customers, accounts }) {
  if (customers.length === 0) {
    return <p className="empty-state">No customers found.</p>;
  }

  return (
    <div className="table-scroll">
      <table>
        <thead>
          <tr>
            <th>Name</th>
            <th>Account number(s)</th>
            <th>Email</th>
            <th>Phone</th>
            <th>Address</th>
          </tr>
        </thead>
        <tbody>
          {customers.map((customer) => (
            <tr key={customer.id}>
              <td>
                <strong>{displayValue(customer.fullName)}</strong>
              </td>
              <td>
                <div
                  aria-label={`Account numbers for ${displayValue(customer.fullName)}`}
                  className="customer-account-list"
                  tabIndex={0}
                >
                  {accounts
                    .filter(
                      (account) =>
                        String(account.customerId) === String(customer.id),
                    )
                    .map((account) => account.accountNumber)
                    .filter(Boolean)
                    .join(", ") || "—"}
                </div>
              </td>
              <td>{displayValue(customer.email)}</td>
              <td>{displayValue(customer.phone)}</td>
              <td>{displayValue(customer.address)}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

// Renders transaction history rows.
function TransactionTable({ transactions }) {
  if (transactions.length === 0) {
    return <p className="empty-state">No transactions found.</p>;
  }

  return (
    <div className="table-scroll">
      <table>
        <thead>
          <tr>
            <th>Transaction ID</th>
            <th>Type</th>
            <th>From customer / account</th>
            <th>To customer / account</th>
            <th>Amount</th>
            <th>Status</th>
            <th>Date</th>
          </tr>
        </thead>
        <tbody>
          {transactions.map((transaction) => (
            <tr key={transaction.transactionId}>
              <td>
                <strong>{displayValue(transaction.transactionId)}</strong>
              </td>
              <td>{displayValue(transaction.transactionType)}</td>
              <td>
                <AccountParty
                  customerName={transaction.sourceCustomerName}
                  accountNumber={transaction.sourceAccountNumber}
                />
              </td>
              <td>
                <AccountParty
                  customerName={transaction.destinationCustomerName}
                  accountNumber={transaction.destinationAccountNumber}
                />
              </td>
              <td>₹ {formatBalance(transaction.amount)}</td>
              <td>
                <span
                  className={`status-pill ${
                    transaction.status?.toUpperCase() === "FAILED"
                      ? "failure"
                      : ""
                  }`}
                >
                  {displayValue(transaction.status)}
                </span>
              </td>
              <td>{displayValue(transaction.createdAt)}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

// Renders a transaction's customer and account identity.
function AccountParty({ customerName, accountNumber }) {
  if (!customerName && !accountNumber) {
    return "—";
  }

  return (
    <div>
      <strong>{displayValue(customerName)}</strong>
      {accountNumber && (
        <small className="cell-subtitle">
          Account: {accountNumber}
        </small>
      )}
    </div>
  );
}

// Renders report rows using the fields present in the data.
function ReportTable({ rows }) {
  if (!rows.length) {
    return <p className="empty-state">No records to display.</p>;
  }

  const columns = Object.keys(rows[0]);
  return (
    <div className="table-scroll">
      <table>
        <thead>
          <tr>
            {columns.map((column) => (
              <th key={column}>{column.replaceAll("_", " ")}</th>
            ))}
          </tr>
        </thead>
        <tbody>
          {rows.map((row, index) => (
            <tr key={row.id ?? row.accountId ?? row.transactionId ?? index}>
              {columns.map((column) => (
                <td key={column}>{displayValue(row[column])}</td>
              ))}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

export default App;
