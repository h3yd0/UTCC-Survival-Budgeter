import { useState, useEffect } from 'react';
import './App.css';

function App() {
    const [budgetSummary, setBudgetSummary] = useState(null);
    const [transactions, setTransactions] = useState([]);
    const [loading, setLoading] = useState(true);

    const [chatHistory, setChatHistory] = useState([
        { sender: 'ai', text: 'หวัดดี! วันนี้มีอะไรให้ช่วยคิดเรื่องเงินไหม?' }
    ]);
    const [chatInput, setChatInput] = useState('');
    const [isChatLoading, setIsChatLoading] = useState(false);

    const [amount, setAmount] = useState('');
    const [description, setDescription] = useState('');

    const USER_ID = 1;

    const fetchSummary = () => fetch(`http://localhost:8080/api/v1/budgets/${USER_ID}/summary`).then(res => res.json()).then(setBudgetSummary).catch(() => {});
    const fetchTransactions = () => fetch(`http://localhost:8080/api/v1/budgets/${USER_ID}/expenses`).then(res => res.json()).then(data => setTransactions(Array.isArray(data) ? data : [])).catch(() => setTransactions([]));

    useEffect(() => {
        Promise.all([fetchSummary(), fetchTransactions()]).then(() => setLoading(false));
    }, []);

    const handleLogExpense = (e) => {
        e.preventDefault();
        setLoading(true);
        fetch('http://localhost:8080/api/v1/budgets/expense', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ userId: USER_ID, amount: parseFloat(amount), category: "FOOD", description: description })
        }).then(() => {
            setAmount(''); setDescription('');
            Promise.all([fetchSummary(), fetchTransactions()]).then(() => setLoading(false));
        });
    };

    const handleChatSubmit = (e) => {
        e.preventDefault();
        if (!chatInput.trim()) return;

        const userMsg = chatInput;
        setChatHistory(prev => [...prev, { sender: 'user', text: userMsg }]);
        setChatInput('');
        setIsChatLoading(true);

        fetch('http://localhost:8080/api/v1/budgets/chat', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                message: userMsg,
                allowance: budgetSummary.dailyAllowance.toString()
            })
        })
            .then(res => res.json())
            .then(data => {
                setChatHistory(prev => [...prev, { sender: 'ai', text: data.reply }]);
                setIsChatLoading(false);
            })
            .catch(() => {
                setChatHistory(prev => [...prev, { sender: 'ai', text: 'การเชื่อมต่อขัดข้อง ลองส่งใหม่นะ' }]);
                setIsChatLoading(false);
            });
    };

    if (loading || !budgetSummary) return <div style={{ color: '#ffca28', marginTop: '20vh', fontSize: '1.2rem' }}>กำลังเชื่อมต่อข้อมูล...</div>;

    return (
        <div className="dashboard-container">
            <h1>ตัวช่วยจัดงบประทังชีวิต UTCC</h1>

            <div className="card main-card">
                <h2>งบที่ใช้ได้ต่อวัน</h2>
                {/* FIXED: Changed summary to budgetSummary below */}
                <div className="huge-number">{budgetSummary.dailyAllowance} ฿</div>
                <p className="ai-advice"><strong>💡 คำแนะนำวันนี้:</strong> {budgetSummary.aiAdvice}</p>
            </div>

            <div className="card chat-card">
                <h3>✨ ผู้ช่วย AI เอาตัวรอด</h3>
                <div className="chat-history">
                    {chatHistory.map((chat, idx) => (
                        <div key={idx} className={`chat-bubble ${chat.sender === 'user' ? 'chat-user' : 'chat-ai'}`}>
                            {chat.sender === 'ai' && <strong>⚠️ คำแนะนำ: </strong>}
                            {chat.text}
                        </div>
                    ))}
                    {isChatLoading && <div className="chat-bubble chat-ai">กำลังพิมพ์...</div>}
                </div>
                <form className="chat-form" onSubmit={handleChatSubmit}>
                    <input type="text" placeholder="ถามคำแนะนำการเอาตัวรอด..." value={chatInput} onChange={(e) => setChatInput(e.target.value)} />
                    <button type="submit">ส่ง</button>
                </form>
            </div>

            <div className="stats-grid">
                <div className="card"><h3>{budgetSummary.daysRemaining} วัน</h3><p>Left</p></div>
                <div className="card"><h3>{budgetSummary.remainingTotal} ฿</h3><p>Remaining</p></div>
                <div className="card"><h3 className="spent">{budgetSummary.totalSpent} ฿</h3><p>Spent</p></div>
            </div>

            <div className="card form-card">
                <h3>บันทึกรายจ่ายด่วน</h3>
                <form onSubmit={handleLogExpense}>
                    <input type="number" placeholder="จำนวนเงิน (บาท)" value={amount} onChange={(e) => setAmount(e.target.value)} required />
                    <input type="text" placeholder="ซื้ออะไรไป?" value={description} onChange={(e) => setDescription(e.target.value)} />
                    <button type="submit">บันทึกรายจ่าย</button>
                </form>
            </div>

            <div className="card history-card">
                <h3>ประวัติการใช้จ่ายล่าสุด</h3>
                <div className="transactions-list">
                    {transactions.map((tx, idx) => (
                        <div key={idx} className="transaction-item">
                            <div className="tx-details"><p className="tx-desc">{tx.description || "ไม่ระบุ"}</p><p className="tx-date">{tx.formattedDate}</p></div>
                            <p className="tx-amount">- {tx.amount} ฿</p>
                        </div>
                    ))}
                </div>
            </div>
        </div>
    );
}

export default App;