import React, { useEffect, useState } from 'react';

const API_BASE = '/api';

export default function App() {
  const [overview, setOverview] = useState(null);
  const [jobs, setJobs] = useState([]);
  const [workflows, setWorkflows] = useState([]);
  const [jobName, setJobName] = useState('');
  const [jobType, setJobType] = useState('ONE_TIME');
  const [cronExpression, setCronExpression] = useState('0 */5 * * * *');
  const [payload, setPayload] = useState('{"task":"sample"}');
  const [error, setError] = useState('');

  const fetchData = async () => {
    try {
      const [ovRes, jobsRes, wfRes] = await Promise.all([
        fetch(`${API_BASE}/dashboard/overview`),
        fetch(`${API_BASE}/jobs`),
        fetch(`${API_BASE}/workflows`)
      ]);
      if (ovRes.ok) setOverview(await ovRes.json());
      if (jobsRes.ok) setJobs(await jobsRes.json());
      if (wfRes.ok) setWorkflows(await wfRes.json());
      setError('');
    } catch (err) {
      setError('Unable to reach Scheduler API at http://localhost:8080');
    }
  };

  useEffect(() => {
    fetchData();
    const timer = setInterval(fetchData, 5000);
    return () => clearInterval(timer);
  }, []);

  const handleCreateJob = async (e) => {
    e.preventDefault();
    if (!jobName.trim()) return;
    const body = {
      name: jobName,
      type: jobType,
      payload,
      ...(jobType === 'CRON' ? { cronExpression } : {})
    };
    const res = await fetch(`${API_BASE}/jobs`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(body)
    });
    if (res.ok) {
      setJobName('');
      fetchData();
    }
  };

  const triggerJob = async (id) => {
    await fetch(`${API_BASE}/jobs/${id}/trigger`, { method: 'POST' });
    fetchData();
  };

  const cancelJob = async (id) => {
    await fetch(`${API_BASE}/jobs/${id}/cancel`, { method: 'POST' });
    fetchData();
  };

  const metrics = overview?.metrics || {};
  const cluster = overview?.cluster || {};
  const health = overview?.health || {};

  return (
    <div className="container">
      <header className="header">
        <div>
          <h1>Distributed Job Scheduler</h1>
          <p className="subtitle">Kafka + Redis + PostgreSQL Control Plane</p>
        </div>
        <div className="cluster-pill">
          <span>Node: <strong>{cluster.nodeId || 'N/A'}</strong></span>
          <span>Leader: <strong>{cluster.isLeader ? 'YES' : cluster.currentLeaderId || 'NO'}</strong></span>
          <span>Status: <strong className={health.status === 'UP' ? 'up' : 'down'}>{health.status || 'UNKNOWN'}</strong></span>
        </div>
      </header>

      {error && <div className="alert">{error}</div>}

      <section className="metrics-grid">
        <div className="card"><span>Total Jobs</span><strong>{metrics.totalJobs ?? 0}</strong></div>
        <div className="card"><span>Queued (Kafka)</span><strong>{metrics.queuedJobs ?? 0}</strong></div>
        <div className="card"><span>Running</span><strong>{metrics.runningJobs ?? 0}</strong></div>
        <div className="card"><span>Completed</span><strong>{metrics.completedJobs ?? 0}</strong></div>
        <div className="card"><span>Retrying</span><strong>{metrics.retryingJobs ?? 0}</strong></div>
        <div className="card"><span>Dead Letter (DLQ)</span><strong>{metrics.deadLetterJobs ?? 0}</strong></div>
      </section>

      <section className="panel">
        <h2>Schedule New Job</h2>
        <form onSubmit={handleCreateJob} className="job-form">
          <input
            type="text"
            placeholder="Job name (e.g. billing-sync)"
            value={jobName}
            onChange={(e) => setJobName(e.target.value)}
            required
          />
          <select value={jobType} onChange={(e) => setJobType(e.target.value)}>
            <option value="ONE_TIME">ONE_TIME</option>
            <option value="CRON">CRON</option>
          </select>
          {jobType === 'CRON' && (
            <input
              type="text"
              placeholder="Cron expression"
              value={cronExpression}
              onChange={(e) => setCronExpression(e.target.value)}
            />
          )}
          <input
            type="text"
            placeholder="JSON payload"
            value={payload}
            onChange={(e) => setPayload(e.target.value)}
          />
          <button type="submit">Create Job</button>
        </form>
      </section>

      <section className="panel">
        <h2>Jobs ({jobs.length})</h2>
        <table>
          <thead>
            <tr>
              <th>ID</th>
              <th>Name</th>
              <th>Type</th>
              <th>Status</th>
              <th>Retries</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {jobs.map((job) => (
              <tr key={job.id}>
                <td>#{job.id}</td>
                <td>{job.name}</td>
                <td>{job.type}</td>
                <td><span className={`badge badge-${job.status}`}>{job.status}</span></td>
                <td>{job.retryCount} / {job.maxRetries}</td>
                <td className="actions">
                  <button onClick={() => triggerJob(job.id)}>Trigger</button>
                  <button className="danger" onClick={() => cancelJob(job.id)}>Cancel</button>
                </td>
              </tr>
            ))}
            {jobs.length === 0 && (
              <tr><td colSpan="6" className="empty">No jobs scheduled yet.</td></tr>
            )}
          </tbody>
        </table>
      </section>

      <section className="panel">
        <h2>Workflows ({workflows.length})</h2>
        <table>
          <thead>
            <tr>
              <th>ID</th>
              <th>Name</th>
              <th>Description</th>
              <th>Status</th>
            </tr>
          </thead>
          <tbody>
            {workflows.map((wf) => (
              <tr key={wf.id}>
                <td>#{wf.id}</td>
                <td>{wf.name}</td>
                <td>{wf.description}</td>
                <td><span className={`badge badge-${wf.status}`}>{wf.status}</span></td>
              </tr>
            ))}
            {workflows.length === 0 && (
              <tr><td colSpan="4" className="empty">No workflows created yet.</td></tr>
            )}
          </tbody>
        </table>
      </section>
    </div>
  );
}
