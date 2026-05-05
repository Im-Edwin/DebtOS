"use client";

import { FormEvent, useMemo, useState } from "react";
import {
  apiCreateDebt,
  apiCreatePayment,
  apiCreateUser,
  apiGetDebts,
  apiGetUsers,
  apiLogin,
  LoginResponse
} from "../lib/api";

type Debt = {
  id: string;
  title: string;
  principal: number;
  dueDate: string;
  status: string;
  paid: number;
  remaining: number;
  user: { id: string; fullName: string };
};

type BasicUser = { id: string; fullName: string; role: string };

function statusLabel(status: string): string {
  switch (status) {
    case "PAID":
      return "Pagada";
    case "OVERDUE":
      return "Vencida";
    case "PENDING":
      return "Pendiente";
    default:
      return status;
  }
}

export default function HomePage() {
  const [session, setSession] = useState<LoginResponse | null>(null);
  const [debts, setDebts] = useState<Debt[]>([]);
  const [users, setUsers] = useState<BasicUser[]>([]);
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  const [email, setEmail] = useState("admin@debtos.local");
  const [password, setPassword] = useState("Admin123!");
  const [debtTitle, setDebtTitle] = useState("Prestamo escolar");
  const [debtAmount, setDebtAmount] = useState("1500");
  const [debtUserId, setDebtUserId] = useState("");
  const [dueDate, setDueDate] = useState(new Date().toISOString().slice(0, 10));
  const [paymentDebtId, setPaymentDebtId] = useState("");
  const [paymentAmount, setPaymentAmount] = useState("250");
  const [newMemberName, setNewMemberName] = useState("");
  const [newMemberEmail, setNewMemberEmail] = useState("");
  const [newMemberPassword, setNewMemberPassword] = useState("");

  const isAdmin = session?.user.role === "ADMIN";

  const totals = useMemo(() => {
    const total = debts.reduce((sum, debt) => sum + debt.principal, 0);
    const paid = debts.reduce((sum, debt) => sum + debt.paid, 0);
    return { total, paid, remaining: Math.max(total - paid, 0) };
  }, [debts]);

  async function loadData(token: string, role: string) {
    setError("");
    try {
      const debtsData = await apiGetDebts(token);
      setDebts(debtsData);
      if (paymentDebtId && !debtsData.find((d: Debt) => d.id === paymentDebtId) && debtsData[0]) {
        setPaymentDebtId(debtsData[0].id);
      }
      if (role === "ADMIN") {
        const usersData = await apiGetUsers(token);
        setUsers(usersData);
        if (debtUserId && !usersData.find((u: BasicUser) => u.id === debtUserId) && usersData[0]) {
          setDebtUserId(usersData[0].id);
        } else if (!debtUserId && usersData[0]) setDebtUserId(usersData[0].id);
      } else {
        setUsers([]);
      }
    } catch (err) {
      setError((err as Error).message);
    }
  }

  async function onLogin(e: FormEvent) {
    e.preventDefault();
    setError("");
    try {
      const auth = await apiLogin(email, password);
      setSession(auth);
      await loadData(auth.accessToken, auth.user.role);
    } catch (err) {
      setError((err as Error).message);
    }
  }

  function logout() {
    setSession(null);
    setDebts([]);
    setUsers([]);
    setError("");
  }

  async function onCreateDebt(e: FormEvent) {
    e.preventDefault();
    if (!session) return;
    setBusy(true);
    setError("");
    try {
      await apiCreateDebt(session.accessToken, {
        title: debtTitle,
        principal: Number(debtAmount),
        dueDate,
        userId: debtUserId
      });
      await loadData(session.accessToken, session.user.role);
    } catch (err) {
      setError((err as Error).message);
    } finally {
      setBusy(false);
    }
  }

  async function onCreatePayment(e: FormEvent) {
    e.preventDefault();
    if (!session) return;
    const debt = debts.find((d) => d.id === paymentDebtId);
    if (!debt) return;
    setBusy(true);
    setError("");
    try {
      await apiCreatePayment(session.accessToken, {
        debtId: debt.id,
        userId: debt.user.id,
        amount: Number(paymentAmount),
        paidAt: new Date().toISOString()
      });
      await loadData(session.accessToken, session.user.role);
    } catch (err) {
      setError((err as Error).message);
    } finally {
      setBusy(false);
    }
  }

  async function onCreateMember(e: FormEvent) {
    e.preventDefault();
    if (!session) return;
    setBusy(true);
    setError("");
    try {
      await apiCreateUser(session.accessToken, {
        fullName: newMemberName.trim(),
        email: newMemberEmail.trim(),
        password: newMemberPassword,
        role: "MEMBER"
      });
      setNewMemberName("");
      setNewMemberEmail("");
      setNewMemberPassword("");
      await loadData(session.accessToken, session.user.role);
    } catch (err) {
      setError((err as Error).message);
    } finally {
      setBusy(false);
    }
  }

  if (!session) {
    return (
      <main className="mx-auto flex min-h-screen max-w-md items-center justify-center p-6">
        <form onSubmit={onLogin} className="w-full space-y-4 rounded-lg border border-slate-800 bg-slate-900 p-6">
          <h1 className="text-2xl font-semibold">DebtOS Family PRO</h1>
          <p className="text-sm text-slate-400">Inicia sesion para gestionar deudas y pagos.</p>
          <input className="w-full rounded bg-slate-800 p-2" value={email} onChange={(e) => setEmail(e.target.value)} />
          <input
            className="w-full rounded bg-slate-800 p-2"
            type="password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
          />
          {error ? <p className="text-sm text-red-400">{error}</p> : null}
          <button className="w-full rounded bg-cyan-600 p-2 font-medium hover:bg-cyan-500">Entrar</button>
        </form>
      </main>
    );
  }

  return (
    <main className="mx-auto max-w-6xl space-y-6 p-6">
      <header className="flex flex-col gap-3 rounded-lg border border-slate-800 bg-slate-900 p-5 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <h1 className="text-2xl font-semibold">DebtOS Family PRO</h1>
          <p className="text-sm text-slate-400">
            Usuario: {session.user.fullName} ({session.user.role})
          </p>
        </div>
        <button
          type="button"
          className="rounded border border-slate-600 px-4 py-2 text-sm hover:bg-slate-800"
          onClick={logout}
        >
          Cerrar sesion
        </button>
      </header>

      {error ? <p className="rounded border border-red-900 bg-red-950/40 p-3 text-sm text-red-200">{error}</p> : null}

      <section className="grid gap-4 md:grid-cols-3">
        <Card title="Deuda total" value={`$${totals.total.toFixed(2)}`} />
        <Card title="Total pagado" value={`$${totals.paid.toFixed(2)}`} />
        <Card title="Saldo pendiente" value={`$${totals.remaining.toFixed(2)}`} />
      </section>

      {isAdmin ? (
        <section className="grid gap-6 lg:grid-cols-3">
          <form onSubmit={onCreateDebt} className="space-y-2 rounded-lg border border-slate-800 bg-slate-900 p-4">
            <h2 className="text-lg font-semibold">Nueva deuda</h2>
            <input className="w-full rounded bg-slate-800 p-2" value={debtTitle} onChange={(e) => setDebtTitle(e.target.value)} />
            <input
              className="w-full rounded bg-slate-800 p-2"
              value={debtAmount}
              onChange={(e) => setDebtAmount(e.target.value)}
              type="number"
              step="0.01"
            />
            <input className="w-full rounded bg-slate-800 p-2" type="date" value={dueDate} onChange={(e) => setDueDate(e.target.value)} />
            <select className="w-full rounded bg-slate-800 p-2" value={debtUserId} onChange={(e) => setDebtUserId(e.target.value)}>
              {users.map((u) => (
                <option key={u.id} value={u.id}>
                  {u.fullName}
                </option>
              ))}
            </select>
            <button disabled={busy} className="rounded bg-cyan-600 px-3 py-2 text-sm hover:bg-cyan-500 disabled:opacity-50">
              Crear deuda
            </button>
          </form>

          <form onSubmit={onCreatePayment} className="space-y-2 rounded-lg border border-slate-800 bg-slate-900 p-4">
            <h2 className="text-lg font-semibold">Registrar pago</h2>
            <select className="w-full rounded bg-slate-800 p-2" value={paymentDebtId} onChange={(e) => setPaymentDebtId(e.target.value)}>
              {debts.map((d) => (
                <option key={d.id} value={d.id}>
                  {d.title} - {d.user.fullName}
                </option>
              ))}
            </select>
            <input
              className="w-full rounded bg-slate-800 p-2"
              value={paymentAmount}
              onChange={(e) => setPaymentAmount(e.target.value)}
              type="number"
              step="0.01"
            />
            <button disabled={busy || debts.length === 0} className="rounded bg-emerald-600 px-3 py-2 text-sm hover:bg-emerald-500 disabled:opacity-50">
              Registrar abono
            </button>
          </form>

          <form onSubmit={onCreateMember} className="space-y-2 rounded-lg border border-slate-800 bg-slate-900 p-4">
            <h2 className="text-lg font-semibold">Nuevo familiar</h2>
            <input className="w-full rounded bg-slate-800 p-2" placeholder="Nombre" value={newMemberName} onChange={(e) => setNewMemberName(e.target.value)} />
            <input className="w-full rounded bg-slate-800 p-2" placeholder="Correo" value={newMemberEmail} onChange={(e) => setNewMemberEmail(e.target.value)} />
            <input
              className="w-full rounded bg-slate-800 p-2"
              type="password"
              placeholder="Contrasena (min 6)"
              value={newMemberPassword}
              onChange={(e) => setNewMemberPassword(e.target.value)}
            />
            <button disabled={busy} className="rounded border border-slate-600 px-3 py-2 text-sm hover:bg-slate-800 disabled:opacity-50">
              Crear usuario
            </button>
          </form>
        </section>
      ) : (
        <p className="rounded-lg border border-slate-800 bg-slate-900 p-4 text-sm text-slate-400">
          Ves solo tus deudas. El administrador es quien registra nuevas obligaciones y abonos.
        </p>
      )}

      <section className="overflow-hidden rounded-lg border border-slate-800 bg-slate-900">
        <table className="w-full text-sm">
          <thead className="bg-slate-800 text-left">
            <tr>
              <th className="p-3">Concepto</th>
              {isAdmin ? <th className="p-3">Familiar</th> : null}
              <th className="p-3">Monto</th>
              <th className="p-3">Pagado</th>
              <th className="p-3">Pendiente</th>
              <th className="p-3">Estado</th>
            </tr>
          </thead>
          <tbody>
            {debts.map((debt) => (
              <tr key={debt.id} className="border-t border-slate-800">
                <td className="p-3">{debt.title}</td>
                {isAdmin ? <td className="p-3">{debt.user.fullName}</td> : null}
                <td className="p-3">${debt.principal.toFixed(2)}</td>
                <td className="p-3">${debt.paid.toFixed(2)}</td>
                <td className="p-3">${debt.remaining.toFixed(2)}</td>
                <td className="p-3">
                  <span className={debt.status === "OVERDUE" ? "font-semibold text-red-400" : ""}>{statusLabel(debt.status)}</span>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </section>
    </main>
  );
}

function Card({ title, value }: { title: string; value: string }) {
  return (
    <article className="rounded-lg border border-slate-800 bg-slate-900 p-4">
      <p className="text-sm text-slate-400">{title}</p>
      <p className="text-2xl font-semibold">{value}</p>
    </article>
  );
}
