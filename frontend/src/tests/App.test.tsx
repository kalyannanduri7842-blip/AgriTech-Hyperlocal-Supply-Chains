import { describe, expect, it } from 'vitest';
import { render, screen } from '@testing-library/react';
import { configureStore } from '@reduxjs/toolkit';
import { Provider } from 'react-redux';
import authReducer from '../store/authSlice';
import { App } from '../App';

describe('AgriConnect App', () => {
  it('renders AgriConnect role portal and authentication screen', () => {
    const store = configureStore({ reducer: { auth: authReducer } });
    render(
      <Provider store={store}>
        <App />
      </Provider>
    );
    expect(screen.getByText('AGRICONNECT')).toBeInTheDocument();
    expect(screen.getByText('Warehouse Manager')).toBeInTheDocument();
    expect(screen.getByText('Access Supply Chain Portal')).toBeInTheDocument();
  });
});
