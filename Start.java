
void main(String[] args) throws NoSuchMethodException, InstantiationException, IllegalAccessException, java.lang.reflect.InvocationTargetException, ClassNotFoundException {
    if (args.length < 3) {
        IO.println("Needs day, extension, and part");
        System.exit(1);
    }
    int dayArg = Integer.parseInt(args[0]);
    String extensionArg = args[1];
    String part = args[2];

    Day day = (Day) Class.forName("Day" + dayArg).getDeclaredConstructor(int.class, String.class).newInstance(dayArg, extensionArg);

    if (part.equals("1")) {
        day.run1();
    } else {
        day.run2();
    }
}
