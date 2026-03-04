import RegisterForm from '../components/users/RegisterForm';
import LoginForm from '../components/users/LoginForm';

export const userRouter = () => {
  return [
    {
      path: 'login',
      Component: LoginForm,
    },
    {
      path: 'register',
      Component: RegisterForm,
    },
  ];
};
