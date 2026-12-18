import React, { useEffect, useRef, useState } from 'react';
import {
  Activity, ArrowDownToLine, ArrowUpRight, BookOpen, Bot, Check, ChevronDown,
  CircleHelp, Command, FileText, Files, FolderOpen, Globe2, History, LayoutDashboard,
  Library, MessageCircle, MoreHorizontal, Paperclip, Plus, Search, Send, Settings2,
  ShieldCheck, Sparkles, UploadCloud, X
} from 'lucide-react';

const initialDocs = [
  { name: 'Employee Handbook 2026.pdf', meta: 'PDF · 2.4 MB · 48 pages', status: 'Ready', color: 'purple' },
  { name: 'Product Architecture.docx', meta: 'DOCX · 840 KB · 26 pages', status: 'Ready', color: 'blue' },
  { name: 'Q3 Customer Research.pdf', meta: 'PDF · 1.8 MB · 32 pages', status: 'Ready', color: 'orange' },
];

const initialMessages = [
  { role: 'assistant', text: 'Welcome to your knowledge workspace. Ask a question about your documents, and I’ll use the available sources to build an answer.' }
];

function Logo() {
  return <div className="brand"><div className="brand-mark"><Sparkles size={19} strokeWidth={2.2}/></div><div><div className="brand-name">knowflow<span>AI</span></div><div className="brand-sub">KNOWLEDGE WORKSPACE</div></div></div>;
}

function Sidebar({ page, setPage, onNewChat }) {
  const nav = [
    { id: 'chat', label: 'AI workspace', icon: MessageCircle },
    { id: 'library', label: 'Knowledge library', icon: Library },
    { id: 'activity', label: 'Activity & insights', icon: Activity },
  ];
  return <aside className="sidebar">
    <Logo />
    <button className="new-chat" onClick={onNewChat}><Plus size={17}/> New conversation <span>⌘ K</span></button>
    <div className="nav-label">WORKSPACE</div>
    <nav>{nav.map(item => { const Icon = item.icon; return <button key={item.id} className={`nav-item ${page === item.id ? 'active' : ''}`} onClick={() => setPage(item.id)}><Icon size={17}/>{item.label}{item.id === 'library' && <span className="nav-count">3</span>}</button>; })}</nav>
    <div className="sidebar-section"><div className="nav-label">RECENT CHATS <button title="View history"><History size={14}/></button></div>
      <button className="recent-chat selected"><span className="recent-dot"/> Employee leave policy</button>
      <button className="recent-chat"><span className="recent-dot muted"/> System architecture overview</button>
      <button className="recent-chat"><span className="recent-dot muted"/> Customer feedback themes</button>
    </div>
    <div className="sidebar-bottom">
      <div className="usage-card"><div className="usage-top"><span>Knowledge base</span><span>3 docs</span></div><div className="usage-track"><div/></div><div className="usage-note">Your sources are ready to explore.</div></div>
      <button className="profile"><div className="avatar">K</div><div className="profile-text"><strong>Workspace owner</strong><span>Personal workspace</span></div><MoreHorizontal size={18} className="muted-icon"/></button>
    </div>
  </aside>;
}

function Header({ page, setPage }) {
  const titles = { chat: ['AI workspace', 'Ask questions. Discover insights.'], library: ['Knowledge library', 'Manage the sources behind your answers.'], activity: ['Activity & insights', 'Understand how your knowledge is being used.'] };
  return <header className="topbar"><div className="mobile-brand"><Logo/></div><div className="breadcrumbs"><span>Workspace</span><span className="crumb-slash">/</span><strong>{titles[page][0]}</strong></div><div className="top-actions"><div className="status-pill"><span className="status-dot"/> All systems operational</div><button className="icon-button" aria-label="Help"><CircleHelp size={18}/></button><button className="icon-button" aria-label="Settings"><Settings2 size={18}/></button><div className="avatar small">K</div></div></header>;
}

function SourcesPanel({ docs, selected, setSelected }) {
  return <aside className="sources-panel"><div className="panel-heading"><div><div className="panel-title">Your sources</div><div className="panel-sub">Ground answers in your knowledge</div></div><button className="icon-button small-button" aria-label="More source options"><MoreHorizontal size={18}/></button></div>
    <div className="source-search"><Search size={15}/><input placeholder="Search documents" aria-label="Search documents"/></div>
    <div className="source-filter"><span>AVAILABLE SOURCES</span><span>{docs.length} documents <ChevronDown size={13}/></span></div>
    <div className="source-list">{docs.map((doc, i) => <button className={`source-item ${selected.includes(doc.name) ? 'source-selected' : ''}`} key={doc.name} onClick={() => setSelected(prev => prev.includes(doc.name) ? prev.filter(x => x !== doc.name) : [...prev, doc.name])}><span className={`file-icon ${doc.color}`}><FileText size={18}/></span><span className="source-copy"><strong>{doc.name}</strong><small>{doc.meta}</small><span className="doc-ready"><Check size={11}/>{doc.status}</span></span><span className={`source-check ${selected.includes(doc.name) ? 'checked' : ''}`}>{selected.includes(doc.name) && <Check size={12}/>}</span></button>)}</div>
    <div className="source-hint"><div className="hint-icon"><ShieldCheck size={17}/></div><div><strong>Source-grounded answers</strong><p>KnowFlow uses selected documents as context and shows where its answers come from.</p></div></div>
    <button className="manage-sources" onClick={() => window.dispatchEvent(new Event('open-library'))}><FolderOpen size={16}/> Manage knowledge base <ArrowUpRight size={14}/></button>
  </aside>;
}

function Citation({ number, title, page }) {
  return <button className="citation" title={`${title}, page ${page}`}><span>{number}</span>{title}<small>p. {page}</small><ArrowUpRight size={12}/></button>;
}

function ChatWorkspace({ docs, setPage }) {
  const [selected, setSelected] = useState(docs.map(d => d.name));
  const [messages, setMessages] = useState(initialMessages);
  const [question, setQuestion] = useState('');
  const [busy, setBusy] = useState(false);
  const inputRef = useRef(null);
  useEffect(() => { const reset = () => { setMessages(initialMessages); setQuestion(''); }; window.addEventListener('new-chat', reset); return () => window.removeEventListener('new-chat', reset); }, []);
  const suggestions = ['What is our annual leave policy?', 'Summarize the product architecture', 'What are the key customer pain points?'];

  async function submit(text = question) {
    const trimmed = text.trim();

    if (!trimmed || busy) return;

    setMessages(prev => [
      ...prev,
      { role: 'user', text: trimmed }
    ]);

    setQuestion('');
    setBusy(true);

    try {
      const response = await fetch('/api/rag/ask', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json'
        },
        body: JSON.stringify({
          question: trimmed
        })
      });

      if (!response.ok) {
        throw new Error(`Request failed with status ${response.status}`);
      }

      const data = await response.json();

      setMessages(prev => [
        ...prev,
        {
          role: 'assistant',
          text: data.answer || 'The backend returned an empty answer.',
          sources: data.sources || []
        }
      ]);
    } catch (error) {
      setMessages(prev => [
        ...prev,
        {
          role: 'assistant',
          text: `Sorry, I couldn't get an answer from the backend. ${error.message}`
        }
      ]);
    } finally {
      setBusy(false);
    }
  }

  return <div className="workspace-grid"><section className="chat-column"><div className="chat-toolbar"><div className="workspace-badge"><span className="workspace-badge-icon"><Sparkles size={14}/></span> Knowledge assistant <span className="beta">BETA</span></div><button className="toolbar-action" onClick={() => setMessages(initialMessages)}><Plus size={15}/> New chat</button></div>
    <div className={`conversation ${messages.length > 1 ? 'has-messages' : ''}`}>
      {messages.length === 1 ? <div className="welcome"><div className="welcome-orb"><div className="orb-core"><Sparkles size={27}/></div><span className="orb-ring ring-one"/><span className="orb-ring ring-two"/></div><div className="eyebrow"><span/> YOUR KNOWLEDGE, CONNECTED</div><h1>Good ideas start<br/>with <span>good questions.</span></h1><p className="welcome-copy">Your documents hold the answers. Let's find them together.</p><div className="suggestion-label">TRY ASKING</div><div className="suggestions">{suggestions.map((s, i) => <button key={s} className="suggestion" onClick={() => submit(s)}><span className={`suggestion-icon s${i}`}><>{i===0?<BookOpen size={16}/>:i===1?<Files size={16}/>:<Globe2 size={16}/>}</></span><span>{s}</span><ArrowUpRight size={15}/></button>)}</div><div className="welcome-foot"><ShieldCheck size={14}/> Answers are grounded in your selected sources <span className="foot-dot">·</span> <button onClick={() => setPage('library')}>Manage sources</button></div></div> : <div className="message-list">{messages.slice(1).map((m, i) => <div key={i} className={`message-row ${m.role}`}><div className={`message-avatar ${m.role}`}>{m.role === 'assistant' ? <Sparkles size={15}/> : 'K'}</div><div className="message-body"><div className="message-name">{m.role === 'assistant' ? 'KnowFlow AI' : 'You'} <span>{m.role === 'assistant' ? '· Answer' : '· Message'}</span></div><p>{m.text}</p>

                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                             {m.role === 'assistant' && m.sources?.length > 0 && (
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                               <div className="answer-sources">
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                 <div className="answer-sources-heading">
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                   <FileText size={14} />
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                   Sources ({m.sources.length})
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                 </div>

                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                 {m.sources.map((source, sourceIndex) => (
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                   <div
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     className="answer-source-card"
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     key={`${source.fileName}-${sourceIndex}`}
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                   >
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     <div className="answer-source-title">
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       <FileText size={15} />
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       <strong>{source.fileName || 'Unknown document'}</strong>
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     </div>

                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     <p className="answer-source-excerpt">
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       {source.excerpt}
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     </p>
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                   </div>
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                 ))}
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                               </div>
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                             )}</div></div>)}{busy && <div className="message-row assistant"><div className="message-avatar assistant"><Sparkles size={15}/></div><div className="message-body"><div className="message-name">KnowFlow AI <span>· Thinking</span></div><div className="typing"><i/><i/><i/></div></div></div>}</div>}
    </div>
    <div className="composer-wrap"><div className="composer"><textarea ref={inputRef} value={question} onChange={e => setQuestion(e.target.value)} onKeyDown={e => { if(e.key==='Enter'&&!e.shiftKey){e.preventDefault();submit();} }} placeholder="Ask anything about your documents..." rows={2}/><div className="composer-bottom"><div className="composer-tools"><button title="Attach a file" onClick={() => setPage('library')}><Paperclip size={16}/><span>Attach</span></button><span className="composer-sep"/><span className="context-indicator"><span/> {selected.length} sources selected</span></div><button className="send-button" disabled={!question.trim() || busy} onClick={() => submit()}><span>Send</span><Send size={15}/></button></div></div><div className="composer-caption">AI can make mistakes. Verify important information with the cited sources.</div></div>
  </section><SourcesPanel docs={docs} selected={selected} setSelected={setSelected}/></div>;
}


function LibraryPage({ docs, setDocs }) {
  const fileRef = useRef(null);
  const [query, setQuery] = useState('');

  async function upload(files) {
    const selectedFiles = Array.from(files || []);

    // The current backend endpoint accepts PDF files only.
    const pdfFiles = selectedFiles.filter(file =>
      file.name.toLowerCase().endsWith('.pdf')
    );

    if (pdfFiles.length === 0) {
      alert('Please select a PDF file.');
      if (fileRef.current) fileRef.current.value = '';
      return;
    }

    // Add visible rows immediately, then update them as processing finishes.
    const uploads = pdfFiles.map((file, index) => ({
      id: `${Date.now()}-${index}-${file.name}`,
      name: file.name,
      meta: `PDF · ${(file.size / 1024 / 1024).toFixed(2)} MB`,
      status: 'Processing',
      color: 'purple'
    }));

    setDocs(prev => [...uploads, ...prev]);

    for (let index = 0; index < pdfFiles.length; index++) {
      const file = pdfFiles[index];
      const uploadRow = uploads[index];

      try {
        const formData = new FormData();
        formData.append('file', file);

        const response = await fetch('/api/v1/documents', {
          method: 'POST',
          body: formData
        });

        const data = await response.json().catch(() => ({}));

        if (!response.ok) {
          throw new Error(
            data.detail ||
            data.message ||
            `Upload failed with HTTP ${response.status}`
          );
        }

        setDocs(prev =>
          prev.map(doc =>
            doc.id === uploadRow.id
              ? {
                  ...doc,
                  documentId: data.documentId,
                  status: 'Ready',
                  meta: `PDF · ${(file.size / 1024 / 1024).toFixed(2)} MB · Version ${data.version ?? 1}`
                }
              : doc
          )
        );
      } catch (error) {
        setDocs(prev =>
          prev.map(doc =>
            doc.id === uploadRow.id
              ? {
                  ...doc,
                  status: 'Failed',
                  meta: error.message
                }
              : doc
          )
        );
      }
    }

    // Allow selecting the same file again.
    if (fileRef.current) {
      fileRef.current.value = '';
    }
  }

  const filtered = docs.filter(doc =>
    doc.name.toLowerCase().includes(query.toLowerCase())
  );

  return (
    <div className="page-content">
      <div className="page-intro">
        <div>
          <div className="eyebrow">
            <span /> KNOWLEDGE MANAGEMENT
          </div>
          <h1>Your knowledge, <span>organized.</span></h1>
          <p>Manage the documents KnowFlow uses to answer your questions.</p>
        </div>

        <button
          className="primary-button"
          onClick={() => fileRef.current?.click()}
        >
          <UploadCloud size={17} /> Upload documents
        </button>

        <input
          ref={fileRef}
          type="file"
          accept=".pdf,application/pdf"
          multiple
          hidden
          onChange={event => upload(event.target.files)}
        />
      </div>

      <div className="stats-grid">
        <div className="stat-card">
          <span className="stat-icon purple"><Files size={18} /></span>
          <span className="stat-label">Total documents</span>
          <strong>{docs.length}</strong>
          <small>Documents shown in this session</small>
        </div>

        <div className="stat-card">
          <span className="stat-icon green"><Check size={18} /></span>
          <span className="stat-label">Ready to query</span>
          <strong>{docs.filter(doc => doc.status === 'Ready').length}</strong>
          <small>Indexed successfully or demo entries</small>
        </div>

        <div className="stat-card">
          <span className="stat-icon blue"><Activity size={18} /></span>
          <span className="stat-label">In progress</span>
          <strong>
            {docs.filter(doc =>
              doc.status === 'Processing' || doc.status === 'Queued'
            ).length}
          </strong>
          <small>Currently processing</small>
        </div>
      </div>

      <div className="library-card">
        <div className="library-head">
          <div>
            <h2>All documents</h2>
            <p>Files available to your knowledge assistant</p>
          </div>

          <div className="library-search">
            <Search size={16} />
            <input
              value={query}
              onChange={event => setQuery(event.target.value)}
              placeholder="Search documents..."
            />
          </div>
        </div>

        <div className="table-head">
          <span>DOCUMENT</span>
          <span>STATUS</span>
          <span>ADDED</span>
          <span />
        </div>

        {filtered.map(doc => (
          <div className="document-row" key={doc.id || doc.name}>
            <span className="document-name">
              <span className={`file-icon ${doc.color}`}>
                <FileText size={18} />
              </span>
              <span>
                <strong>{doc.name}</strong>
                <small title={doc.meta}>{doc.meta}</small>
              </span>
            </span>

            <span>
              <span
                className={`status-tag ${
                  doc.status === 'Ready'
                    ? 'ready'
                    : doc.status === 'Failed'
                      ? 'failed'
                      : 'queued'
                }`}
              >
                <span />{doc.status}
              </span>
            </span>

            <span className="added-date">
              {doc.documentId ? 'Just now' : 'Demo / session'}
            </span>

            <button
              className="icon-button"
              aria-label={`Options for ${doc.name}`}
              title={doc.status === 'Failed' ? doc.meta : doc.name}
            >
              <MoreHorizontal size={18} />
            </button>
          </div>
        ))}

        {!filtered.length && (
          <div className="empty-state">No documents match that search.</div>
        )}

        <div className="table-footer">
          Showing {filtered.length} of {docs.length} documents
          <span>Uploads are sent to the KnowFlow AI backend</span>
        </div>
      </div>
    </div>
  );
}


function ActivityPage() {
  return <div className="page-content"><div className="page-intro"><div><div className="eyebrow"><span/> WORKSPACE OVERVIEW</div><h1>See your knowledge <span>at work.</span></h1><p>A quick look at your workspace activity and answer quality.</p></div></div><div className="stats-grid"><div className="stat-card"><span className="stat-icon purple"><MessageCircle size={18}/></span><span className="stat-label">Questions asked</span><strong>24</strong><small>Demo data</small></div><div className="stat-card"><span className="stat-icon green"><ShieldCheck size={18}/></span><span className="stat-label">Answers with sources</span><strong>92%</strong><small>Illustrative metric only</small></div><div className="stat-card"><span className="stat-icon blue"><Files size={18}/></span><span className="stat-label">Indexed chunks</span><strong>186</strong><small>Demo data</small></div></div><div className="library-card insights-card"><div className="library-head"><div><h2>Recent activity</h2><p>Activity feed will be connected to backend events</p></div></div>{[['Document library opened','A knowledge collection was viewed','2 min ago'],['Question answered','Employee leave policy · Demo event','15 min ago'],['Document indexed','Employee Handbook 2026.pdf · Demo event','Yesterday']].map(([a,b,c])=><div className="activity-row" key={a}><div className="activity-symbol"><Activity size={17}/></div><div><strong>{a}</strong><p>{b}</p></div><time>{c}</time></div>)}</div></div>;
}

export default function App() {
  const [page, setPage] = useState('chat');
  const [docs, setDocs] = useState(initialDocs);
  function newChat() { setPage('chat'); window.dispatchEvent(new Event('new-chat')); }
  useEffect(() => { const goLibrary = () => setPage('library'); window.addEventListener('open-library', goLibrary); return () => window.removeEventListener('open-library', goLibrary); }, []);
  return <div className="app-shell"><Sidebar page={page} setPage={setPage} onNewChat={newChat}/><main className="main-area"><Header page={page} setPage={setPage}/>{page === 'chat' ? <ChatWorkspace key="chat" docs={docs} setPage={setPage}/> : page === 'library' ? <LibraryPage docs={docs} setDocs={setDocs}/> : <ActivityPage/>}</main></div>;
}

