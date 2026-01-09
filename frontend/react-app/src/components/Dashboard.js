import React from 'react';
import { Link } from 'react-router-dom';

export default function Dashboard(){
  // In production fetch elections
  const elections = [ {id: '11111111-1111-1111-1111-111111111111', name: 'Sample Election'} ];
  return (
    <div>
      <h3>Voter Dashboard</h3>
      <ul>
        {elections.map(e => (
          <li key={e.id}>{e.name} - <Link to={`/vote/${e.id}`}>Vote</Link></li>
        ))}
      </ul>
    </div>
  );
}
