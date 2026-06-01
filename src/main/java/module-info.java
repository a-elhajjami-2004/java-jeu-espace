module com.javaproject.jeuespace {
	requires javafx.controls;
	requires javafx.fxml;
	requires javafx.media;

	requires com.almasb.fxgl.all;

	opens com.javaproject.jeuespace to javafx.fxml, com.almasb.fxgl.all;
	exports com.javaproject.jeuespace;
}