import { useEffect, useState } from 'react';
import { PayrollApi } from '../api';
import { errMsg } from '../api/http';
import { Alert } from '../components/ui';
import { currentMonth, money } from '../utils';

export default function Payroll() {
  const [month, setMonth] = useState(currentMonth());
  const [slip, setSlip] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    setError('');
    PayrollApi.mine(month).then(setSlip).catch((e) => setError(errMsg(e)));
  }, [month]);

  const download = async () => {
    try {
      const blob = await PayrollApi.pdf(month);
      const url = URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url; a.download = `payslip-${month}.pdf`; a.click();
      URL.revokeObjectURL(url);
    } catch (e) { setError(errMsg(e)); }
  };

  const lines = slip ? [
    ['Basic', slip.basic], ['House rent allowance', slip.hra], ['Other allowances', slip.allowances],
  ] : [];
  const cuts = slip ? [
    ['Provident fund', slip.providentFund], ['Income tax', slip.incomeTax],
    [`Unpaid leave (${slip.unpaidLeaveDays} days)`, slip.unpaidLeaveDeduction],
  ] : [];

  return (
    <>
      <header className="page-head"><h1>Payslips</h1></header>
      <div className="row bar">
        <label>Month<input type="month" value={month} max={currentMonth()} onChange={(e) => e.target.value && setMonth(e.target.value)} /></label>
        <button className="btn" onClick={download} disabled={!slip}>Download PDF</button>
      </div>
      <Alert>{error}</Alert>
      {slip && (
        <section className="panel slip">
          <h2>{slip.employeeName} · {slip.month}</h2>
          <table className="table compact">
            <tbody>
              {lines.map(([k, v]) => <tr key={k}><td>{k}</td><td className="num">{money(v)}</td></tr>)}
              <tr className="strong"><td>Gross pay</td><td className="num">{money(slip.gross)}</td></tr>
              {cuts.map(([k, v]) => <tr key={k}><td>{k}</td><td className="num">− {money(v)}</td></tr>)}
              <tr className="strong total"><td>Net pay</td><td className="num">{money(slip.net)}</td></tr>
            </tbody>
          </table>
          <p className="muted small">Sample calculation for demonstration; not a statutory payslip.</p>
        </section>
      )}
    </>
  );
}
